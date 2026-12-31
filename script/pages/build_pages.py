#!/usr/bin/env python3
"""Build the MkDocs site source from the wiki submodule for GitHub Pages.

The wiki submodule stays read-only and keeps serving GitHub wiki. This script
copies the published pages into pages-docs/ with site-specific adjustments:

- English pages at the root, zh-CN pages under zh/.
- The Home pages keep the centered badge block (<div align="center">...</div>);
  its Markdown badges are converted to HTML because Python-Markdown passes a
  raw HTML block through untouched.
- Images (repo files and wiki media files) are copied
  into pages-docs/assets/ and rewritten to local links, so the Pages site
  serves them same-origin instead of redirecting through github.com.
- Absolute GitHub wiki URLs are rewritten to relative .md links so MkDocs
  resolves them against use_directory_urls. Wiki pages that are not published
  here (e.g. the retired 隐私协议 placeholder) keep their GitHub URL.
"""

import json
import posixpath
import re
import shutil
import sys
from html import escape
from pathlib import Path
from typing import Optional

REPO_ROOT = Path(__file__).resolve().parents[2]
WIKI_DIR = REPO_ROOT / "wiki"
DOCS_DIR = Path(__file__).resolve().parent / "pages-docs"
STATIC_DIR = Path(__file__).resolve().parent / "static"

WIKI_URL_PREFIX = "https://github.com/hushenghao/AndroidEasterEggs/wiki/"

# Wiki pages published to the site; Home becomes the language's index page.
PAGES = [
    "Home",
    "Android-versions",
    "Project-timeline",
    "Neko-Cats",
    "The-application-failed-to-uninstall",
    "Sponsor",
    "Privacy-policy",
]

# One entry per published language: wiki locale ("" = English, pages at the
# wiki root) -> docs URL prefix ("" = English, pages at the docs root).
# Adding a language means adding it here (plus the five translated pages in
# the wiki), an extra.alternate entry and a not_in_nav pattern in mkdocs.yml.
LANGUAGES = {
    "": "",
    "zh-CN": "zh",
}


def build_language_maps():
    """Derive the wiki-to-docs source/target maps from PAGES and LANGUAGES."""
    sources = []
    targets = {}
    for locale, prefix in LANGUAGES.items():
        for page in PAGES:
            suffix = f"-{locale}" if locale else ""
            slug = "index.md" if page == "Home" else f"{page.lower()}.md"
            target = posixpath.join(prefix, slug) if prefix else slug
            source = (
                f"locale/{locale}/{page}{suffix}.md" if locale else f"{page}.md"
            )
            sources.append((source, target))
            targets[f"{page}{suffix}".lower()] = target
    return sources, targets


SOURCES, PAGE_TARGETS = build_language_maps()

BADGE_BLOCK = re.compile(r'<div align="center">(.*?)</div>', re.DOTALL)
# URLs may contain balanced parentheses (e.g. the Crowdin badge query has
# local-name()), so they cannot be matched with a plain negated ")" class.
BADGE_LINK = re.compile(
    r"\[!\[([^\]]*)\]\(((?:[^()\s]|\([^()\s]*\))+)\)\]"
    r"\(((?:[^()\s]|\([^()\s]*\))+)\)"
)
BADGE_IMAGE = re.compile(
    r"!\[([^\]]*)\]\(((?:[^()\s]|\([^()\s]*\))+)\)"
)

# Images referenced by the wiki pages. Repo files are copied from the
# working tree; wiki-only files under media/ are copied from the wiki
# submodule (same markup renders on GitHub wiki and on the Pages site).
GITHUB_IMAGE_URL = re.compile(
    r"""https://github\.com/hushenghao/AndroidEasterEggs/(?:blob|raw)/main/[^\s)"'<>?]+(?:\?raw=true)?"""
    r"""|https://raw\.githubusercontent\.com/hushenghao/AndroidEasterEggs/main/[^\s)"'<>?]+"""
)
WIKI_MEDIA_URL = re.compile(r"""(?<![\w./-])(?:\./)?media/[^\s)"'<>]+""")
HTML_IMAGE_TAG = re.compile(r"<(?:img|source)\b[^>]*>")

REPO_URL_PREFIXES = (
    "https://github.com/hushenghao/AndroidEasterEggs/blob/main/",
    "https://github.com/hushenghao/AndroidEasterEggs/raw/main/",
    "https://raw.githubusercontent.com/hushenghao/AndroidEasterEggs/main/",
)

COPIED_ASSETS: set[str] = set()

# Material renders the theme toggle before the language switcher; flex order
# swaps them visually (search first, then language, then theme, then repo).
# Brand colors come from the app icon: dark teal header with the bright
# Android green as accent, in both color schemes.
SITE_CSS = """\
:root > * {
    --md-primary-fg-color: #0f2e2a;
    --md-primary-fg-color--light: #1c4a42;
    --md-primary-fg-color--dark: #0b211e;
    --md-accent-fg-color: #37a65f;
}

/* The color scheme attribute lives on <body>, not <html> */
body[data-md-color-scheme="slate"] {
    --md-primary-fg-color: #12332d;
    --md-accent-fg-color: #4cc96b;
}

.md-header__inner > label[for="__search"],
.md-header__inner > .md-search {
    order: 1;
}

.md-header__inner > div.md-header__option {
    order: 2;
}

.md-header__inner > form.md-header__option {
    order: 3;
}

.md-header__inner > .md-header__source {
    order: 4;
}

/* Python-Markdown appends a phantom empty <tbody> row to header-only
   tables (GitHub renders them without one); hide fully-empty rows. */
.md-typeset table tbody tr:not(:has(td:not(:empty))) {
    display: none;
}
"""

# Sidebar navigation label translations, injected into assets/site.js.
# Keyed by the LANGUAGES docs prefix; English needs no entry. Adding a
# language means adding its dictionary here (plus LANGUAGES above).
NAV_LABELS = {
    "zh": {
        "Home": "首页",
        "Android Versions": "Android 版本",
        "Project Timeline": "项目时间线",
        "Neko Cats": "猫彩蛋",
        "FAQ": "常见问题",
        "The application failed to uninstall": "应用卸载失败",
        "Sponsor": "捐赠",
        "Privacy Policy": "隐私协议",
        "Downloads": "下载",
        "Developers": "开发人员",
        "License": "开源协议",
        "Contributing": "参与贡献",
        "Translation": "翻译",
        "Pgyer (beta)": "蒲公英 (beta)",
    },
}


def build_site_js() -> str:
    labels = json.dumps(NAV_LABELS, ensure_ascii=False, indent=4)
    return SITE_JS.replace("/*__NAV_LABELS__*/{}", labels)


# Rewrite the header language switcher to the current page's counterpart
# instead of the other language's home page. The canonical URL always
# carries the deployed path of the current page, so this works under any
# hosting root; local previews link to the deployed counterpart page.
# Language roots come from the switcher itself, so new languages need no
# changes here (longest root prefix wins).
SITE_JS = """\
var NAV_LABELS = /*__NAV_LABELS__*/{};

/* Sidebar sections pre-expanded by title text (must match the mkdocs.yml
   nav keys); matched BEFORE label localization swaps the text. */
var EXPANDED_NAV_SECTIONS = ["Downloads"];

function expandNavSections() {
    document.querySelectorAll(".md-sidebar--primary label.md-nav__link").forEach(function (label) {
        var title = (label.textContent || "").trim();
        if (EXPANDED_NAV_SECTIONS.indexOf(title) === -1 || !label.htmlFor) {
            return;
        }
        var toggle = document.getElementById(label.htmlFor);
        if (toggle && !toggle.checked) {
            toggle.checked = true;
        }
    });
}

/* Directory-relative href from the directory of fromDir (a page URL:
   trailing "/" is optional, "index.html" forms are normalized away) to
   an absolute directory path toPath (ending in "/"). Algorithm: drop the
   common prefix, climb back with "..", descend into the remainder. */
function relativeHref(toPath, fromDir) {
    var from = fromDir.replace(/(index\.html?)?$/, "").split("/");
    var to = toPath.split("/");
    var i = 0;
    while (i < from.length - 1 && i < to.length - 1 && from[i] === to[i]) {
        i++;
    }
    var parts = [];
    for (var k = i; k < from.length - 1; k++) {
        parts.push("..");
    }
    for (var j = i; j < to.length - 1; j++) {
        parts.push(to[j]);
    }
    var rel = parts.join("/");
    return rel === "" ? "./" : rel + "/";
}

/* Point the header language switcher and the sidebar navigation at the
   current page's counterparts. The canonical URL provides the page slug;
   the hosting root is derived from the current page URL itself (it is
   <root><langPrefix><slug>, whatever the deployment form: project
   subpath, plain local root or file://). Language prefixes come from the
   switcher, so new languages need no changes here. */
function updateLanguageLinks() {
    var links = document.querySelectorAll(".md-select__link[hreflang]");
    var byLang = {};
    links.forEach(function (link) {
        byLang[link.getAttribute("hreflang")] = link.getAttribute("href");
    });
    var langs = Object.keys(byLang);
    var canonical = document.querySelector('link[rel="canonical"]');
    if (!langs.length || !canonical) {
        return;
    }
    var canonicalPath = new URL(canonical.href).pathname;
    langs.sort(function (a, b) {
        return byLang[b].length - byLang[a].length;
    });
    var current = null;
    for (var i = 0; i < langs.length; i++) {
        if (canonicalPath.indexOf(byLang[langs[i]]) === 0) {
            current = langs[i];
            break;
        }
    }
    if (!current) {
        return;
    }
    var slug = canonicalPath.slice(byLang[current].length);
    var langPrefix = byLang[current].slice(byLang.en.length);
    var tail = "/" + langPrefix + slug;
    var cur = location.pathname.replace(/index\\.html?$/i, "");
    if (cur.slice(cur.length - tail.length) !== tail) {
        return;
    }
    var root = cur.slice(0, cur.length - tail.length);
    var localRoots = {};
    for (var l = 0; l < langs.length; l++) {
        var lang = langs[l];
        var pfx = byLang[langs[l]].slice(byLang.en.length).replace(/\\/$/, "");
        localRoots[langs[l]] = root + (pfx ? "/" + pfx : "");
    }
    function languageDirs(lang) {
        /* root may be an empty string (plain local root = "/"), already
           ending in "/", so only non-empty roots get the separator */
        var languageRoot = localRoots[lang] === "" ? "/" : localRoots[lang] + "/";
        return languageRoot;
    }
    links.forEach(function (link) {
        var target = languageDirs(link.getAttribute("hreflang")) + slug;
        link.setAttribute("href", relativeHref(target, cur));
    });
    expandNavSections();
    localizeNav(current, languageDirs, relativeHref, cur, byLang);
}

/* Localize the primary sidebar navigation for non-English pages: entries
   pointing at English pages get rewritten to the language's counterpart
   (relative href) and their labels translated via NAV_LABELS. External
   links keep their href and only get a translated label. */
function localizeNav(current, languageDirs, relativeHref, fromDir, byLang) {
    var labels = NAV_LABELS[current];
    if (!labels) {
        return;
    }
    var enDir = languageDirs("en");
    var enCanonicalRoot = byLang.en;
    var ownDir = languageDirs(current);
    function entrySlug(href) {
        if (!href) {
            return null;
        }
        var resolved = new URL(href, location.href);
        if (resolved.origin !== location.origin) {
            return null;
        }
        var p = resolved.pathname;
        for (var lang in byLang) {
            if (lang !== "en" && p.indexOf(byLang[lang]) === 0) {
                return null;
            }
        }
        /* Prefer the local hosting root: tree links resolve against the
           page URL, so under most hosting forms the target carries the
           local root prefix. The deployed root is only a fallback for
           mismatched forms. */
        if (p === enDir) {
            return "";
        }
        if (p.indexOf(enDir) === 0) {
            return p.slice(enDir.length);
        }
        if (enCanonicalRoot && p.indexOf(enCanonicalRoot) === 0) {
            return p.slice(enCanonicalRoot.length);
        }
        return p.charAt(0) === "/" ? p.slice(1) : p;
    }
    document.querySelectorAll(".md-sidebar--primary .md-nav__link").forEach(function (a) {
        var entrySlugValue = entrySlug(a.getAttribute("href"));
        if (entrySlugValue !== null) {
            var target = ownDir + entrySlugValue;
            a.setAttribute("href", relativeHref(target, fromDir));
        }
        var ell = a.querySelector(".md-ellipsis");
        var label = ell ? ell.textContent.trim() : "";
        if (ell && labels[label]) {
            ell.textContent = labels[label];
        }
    });
    document.querySelectorAll(".md-sidebar--primary .md-nav__title .md-ellipsis").forEach(function (ell) {
        var label = ell.textContent.trim();
        if (labels[label]) {
            ell.textContent = labels[label];
        }
    });
}

/* Material renders mermaid diagrams lazily with a fixed theme and never
   re-renders them on palette switches (its themeCSS variables adapt some
   diagram types live, but e.g. timeline bakes in a light theme). Material
   reads each source from the static <pre> markup and then replaces the
   element, so the sources are snapshotted here into document order before
   that happens, and stale diagrams are re-rendered from the snapshots on
   scheme changes. The mermaid global-config hook below makes Material's
   own first render follow the active scheme. */
var MERMAID_SOURCES = [];
var MERMAID_THEME_ATTR = "data-mermaid-theme";
var mermaidRenderToken = 0;
var mermaidFollowUp = 0;

Array.prototype.forEach.call(
    document.querySelectorAll("pre.mermaid > code"),
    function (code) {
        var source = (code.textContent || "").trim();
        if (source) {
            MERMAID_SOURCES.push(source);
        }
    }
);

function mermaidTheme(scheme) {
    return scheme === "slate" ? "dark" : "default";
}

/* mermaid.js is loaded by Material from the CDN; catch the moment the
   global appears (before Material initializes it) to pin the theme, so
   the lazy first render already matches the scheme. Material's own
   initialize call merges its options without resetting the theme. */
try {
    var mermaidGlobal;
    Object.defineProperty(window, "mermaid", {
        configurable: true,
        get: function () {
            return mermaidGlobal;
        },
        set: function (value) {
            mermaidGlobal = value;
            if (value && value.initialize) {
                /* mermaid.initialize resets its config, so Material's later
                   theme-less call would wipe a plain theme pin. Wrap it and
                   inject the theme into every theme-less call instead. */
                var originalInitialize = value.initialize;
                value.initialize = function (options) {
                    options = options || {};
                    if (!options.theme) {
                        options.theme = mermaidTheme(document.body.dataset.mdColorScheme);
                    }
                    return originalInitialize.call(value, options);
                };
            }
        }
    });
} catch (e) {
    /* defineProperty unavailable; diagrams keep Material's fixed theme */
}

function rerenderMermaid() {
    if (!window.mermaid || !MERMAID_SOURCES.length) {
        return;
    }
    var scheme = document.body.dataset.mdColorScheme;
    var pending = [];
    /* div.mermaid placeholders appear in the order of the snapshotted
       sources; only Material-rendered ones (an svg inside) are ours to
       redraw — pending placeholders get the theme from the config. */
    Array.prototype.forEach.call(
        document.querySelectorAll("div.mermaid"),
        function (el, index) {
            if (MERMAID_SOURCES[index] !== undefined &&
                el.querySelector("svg") &&
                el.getAttribute(MERMAID_THEME_ATTR) !== scheme) {
                pending.push([el, MERMAID_SOURCES[index]]);
            }
        }
    );
    if (!pending.length) {
        return;
    }
    var token = ++mermaidRenderToken;
    window.mermaid.initialize({ startOnLoad: false, theme: mermaidTheme(scheme) });
    pending.forEach(function (pair) {
        /* Material's renders tag the container data-processed; mermaid.run
           skips processed nodes, so lift the tag before redrawing. */
        pair[0].removeAttribute("data-processed");
        pair[0].textContent = pair[1];
    });
    window.mermaid.run({ nodes: pending.map(function (pair) { return pair[0]; }) })
        .then(function () {
            pending.forEach(function (pair) {
                pair[0].setAttribute(MERMAID_THEME_ATTR, scheme);
            });
            if (token !== mermaidRenderToken) {
                rerenderMermaid();
            }
        })
        .catch(function () {
            /* Sources stay snapshotted; the next scheme change retries. */
        });
}

new MutationObserver(function () {
    rerenderMermaid();
    /* A lazy render still in flight when the scheme changed finishes with
       the old theme; catch it once rendering has settled. */
    clearTimeout(mermaidFollowUp);
    mermaidFollowUp = setTimeout(rerenderMermaid, 3000);
}).observe(document.body, { attributes: true, attributeFilter: ["data-md-color-scheme"] });

if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", updateLanguageLinks);
} else {
    updateLanguageLinks();
}
"""


def render_badges(text: str) -> str:
    """Turn the Home badge block's Markdown badges into raw HTML.

    Python-Markdown passes a raw HTML block through untouched, so Markdown
    image syntax inside <div align="center"> would be printed literally;
    GitHub's renderer handles it. Emitting HTML keeps both sites identical
    without enabling Markdown-in-HTML for the whole site.
    """

    def convert_block(match: re.Match) -> str:
        def image_link(link: re.Match) -> str:
            alt, src, href = link.group(1), link.group(2), link.group(3)
            return (
                f'<a href="{escape(href)}">'
                f'<img alt="{escape(alt)}" src="{escape(src)}" />'
                "</a>"
            )

        def image(img: re.Match) -> str:
            return (
                f'<img alt="{escape(img.group(1))}" '
                f'src="{escape(img.group(2))}" />'
            )

        body = match.group(1)
        badge_starts = [
            found.start()
            for found in (BADGE_LINK.search(body), BADGE_IMAGE.search(body))
            if found is not None
        ]
        if not badge_starts:
            return f'<div align="center">{body}</div>'

        # GitHub turns the raw HTML above the first Markdown badge into its
        # own line, then renders the remaining badges as one inline paragraph
        # that wraps naturally. Mirror that instead of forcing <br> breaks
        # (the wiki source has an invalid </br> after the install badge).
        start = min(badge_starts)
        header = body[:start].strip()
        badges = body[start:].replace("</br>", "")
        badges = BADGE_LINK.sub(image_link, badges)
        badges = BADGE_IMAGE.sub(image, badges)
        return f'<div align="center">\n{header}\n<p>{badges}</p>\n</div>'

    return BADGE_BLOCK.sub(convert_block, text, count=1)


def docs_asset_path(repo_relative_path: str) -> str:
    """Map a repository asset path to its path inside pages-docs."""
    if repo_relative_path.startswith("assets/"):
        return repo_relative_path
    return posixpath.join("assets/images", repo_relative_path)


def copy_asset(source: Path, docs_relative_path: str) -> str:
    if not source.is_file():
        sys.exit(f"missing asset referenced by the wiki: {source}")
    if docs_relative_path not in COPIED_ASSETS:
        destination = DOCS_DIR / docs_relative_path
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(source, destination)
        COPIED_ASSETS.add(docs_relative_path)
    return docs_relative_path


def copy_repo_asset(repo_relative_path: str) -> str:
    return copy_asset(
        REPO_ROOT / repo_relative_path, docs_asset_path(repo_relative_path)
    )


def copy_wiki_asset(wiki_relative_path: str) -> str:
    docs_relative_path = posixpath.join(
        "assets/wiki-media", wiki_relative_path[len("media/"):]
    )
    return copy_asset(WIKI_DIR / wiki_relative_path, docs_relative_path)


def local_asset_for_url(url: str) -> Optional[str]:
    """Return the docs-relative local copy for a wiki image URL."""
    if url.startswith("./"):
        url = url[2:]
    if url.startswith("media/"):
        return copy_wiki_asset(url)
    for prefix in REPO_URL_PREFIXES:
        if url.startswith(prefix):
            repo_relative_path = url[len(prefix):].split("?", 1)[0]
            return copy_repo_asset(repo_relative_path)
    return None


def source_relative_url(target_file: str, docs_relative_path: str) -> str:
    source_dir = posixpath.dirname(target_file) or "."
    return posixpath.relpath(docs_relative_path, source_dir)


def output_relative_url(target_file: str, docs_relative_path: str) -> str:
    source_dir = posixpath.dirname(target_file)
    depth = len([part for part in source_dir.split("/") if part])
    if posixpath.basename(target_file) != "index.md":
        depth += 1
    return posixpath.join(*([".."] * depth + [docs_relative_path]))


def localize_images(text: str, target_file: str) -> str:
    """Rewrite external and wiki-relative images to local pages-docs assets.

    Markdown images are resolved by MkDocs relative to the source page, so
    they get source-relative URLs. Raw HTML <img>/<source> tags are passed
    through untouched by MkDocs, so they get URLs relative to the rendered
    page directory instead.
    """

    def replace_urls(chunk: str, relative_url) -> str:
        def replace(match: re.Match) -> str:
            docs_relative_path = local_asset_for_url(match.group(0))
            if docs_relative_path is None:
                return match.group(0)
            return relative_url(target_file, docs_relative_path)

        chunk = GITHUB_IMAGE_URL.sub(replace, chunk)
        return WIKI_MEDIA_URL.sub(replace, chunk)

    text = HTML_IMAGE_TAG.sub(
        lambda match: replace_urls(match.group(0), output_relative_url), text
    )
    return replace_urls(text, source_relative_url)


def rewrite_links(text: str, source_dir: str) -> str:
    def replace(match: re.Match) -> str:
        target = PAGE_TARGETS.get(match.group(1).lower())
        if target is None:
            return match.group(0)
        return posixpath.relpath(target, source_dir or ".")

    pattern = re.escape(WIKI_URL_PREFIX) + r"([A-Za-z0-9\-_%]+)"
    return re.sub(pattern, replace, text)


def main() -> None:
    if not (WIKI_DIR / "Home.md").is_file():
        sys.exit("wiki submodule is not checked out; run: git submodule update --init")
    if DOCS_DIR.exists():
        shutil.rmtree(DOCS_DIR)
    for source, target in SOURCES:
        source_path = WIKI_DIR / source
        if not source_path.is_file():
            sys.exit(f"missing wiki page: {source}")
        target_path = DOCS_DIR / target
        target_path.parent.mkdir(parents=True, exist_ok=True)
        text = source_path.read_text(encoding="utf-8")
        text = render_badges(text)
        text = rewrite_links(text, posixpath.dirname(target))
        text = localize_images(text, target)
        target_path.write_text(text, encoding="utf-8")
        print(f"  {source} -> {target}")
    assets_dir = DOCS_DIR / "assets"
    assets_dir.mkdir(parents=True, exist_ok=True)
    (assets_dir / "site.css").write_text(SITE_CSS, encoding="utf-8")
    (assets_dir / "site.js").write_text(build_site_js(), encoding="utf-8")
    # Logo/favicon referenced by mkdocs.yml; copied so the theme stays same-origin.
    copy_repo_asset("assets/image/ic_launcher_round.png")
    if STATIC_DIR.is_dir():
        for static_file in sorted(STATIC_DIR.rglob("*")):
            if static_file.is_file():
                rel = static_file.relative_to(STATIC_DIR)
                dest = DOCS_DIR / rel
                dest.parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(static_file, dest)
                print(f"  static/{rel} -> {rel}")
    print(
        "  <site css/js/logo> -> assets/site.css, "
        "assets/site.js, assets/image/ic_launcher_round.png"
    )


if __name__ == "__main__":
    main()
