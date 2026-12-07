package com.dede.android_eggs.tasks

import com.android.build.api.artifact.SingleArtifact
import com.dede.android_eggs.dls.EGG_TASK_GROUP
import com.dede.android_eggs.dls.androidAppComponent
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.internal.extensions.stdlib.capitalized
import org.gradle.kotlin.dsl.register
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

abstract class CheckManifestPermissionsTask : DefaultTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val mergedManifestFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val allowlistFile: RegularFileProperty

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @TaskAction
    fun check() {
        val allowlist = parseAllowlist(allowlistFile.get().asFile.readLines())
        val manifestSnapshot = parseManifest(mergedManifestFile.get().asFile)

        val violations = mutableListOf<String>()
        val unusedAllowlist = mutableListOf<String>()

        for ((name, actualMaxSdk) in manifestSnapshot.permissions) {
            if (!allowlist.permissions.containsKey(name)) {
                violations += "Unexpected permission: $name"
                continue
            }
            val allowedMaxSdk = allowlist.permissions[name]
            if (allowedMaxSdk != null) {
                if (actualMaxSdk == null || actualMaxSdk > allowedMaxSdk) {
                    violations += "Permission $name must have android:maxSdkVersion <= $allowedMaxSdk (found: $actualMaxSdk)"
                }
            }
        }

        for (query in manifestSnapshot.queries) {
            if (!allowlist.queries.contains(query)) {
                violations += "Unexpected <queries> entry: $query"
            }
        }

        for (allowedName in allowlist.permissions.keys) {
            if (!manifestSnapshot.permissions.containsKey(allowedName)) {
                unusedAllowlist += "permission:$allowedName"
            }
        }
        for (allowedQuery in allowlist.queries) {
            if (!manifestSnapshot.queries.contains(allowedQuery)) {
                unusedAllowlist += allowedQuery
            }
        }

        val reportLines = buildList {
            add("Merged manifest: ${mergedManifestFile.get().asFile.absolutePath}")
            add("Permissions (${manifestSnapshot.permissions.size}):")
            manifestSnapshot.permissions.toSortedMap().forEach { (name, maxSdk) ->
                val suffix = if (maxSdk != null) " (maxSdkVersion=$maxSdk)" else ""
                add("  - $name$suffix")
            }
            add("Queries (${manifestSnapshot.queries.size}):")
            manifestSnapshot.queries.sorted().forEach { query ->
                add("  - $query")
            }
            if (unusedAllowlist.isNotEmpty()) {
                add("Unused allowlist entries (${unusedAllowlist.size}):")
                unusedAllowlist.forEach { add("  - $it") }
            }
            if (violations.isNotEmpty()) {
                add("Violations (${violations.size}):")
                violations.forEach { add("  - $it") }
            }
        }

        val reportOut = reportFile.get().asFile
        reportOut.parentFile.mkdirs()
        reportOut.writeText(reportLines.joinToString("\n") + "\n")

        if (unusedAllowlist.isNotEmpty()) {
            logger.lifecycle(
                "Manifest allowlist entries not present in this variant: ${unusedAllowlist.joinToString(", ")}"
            )
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                buildString {
                    appendLine("Merged manifest permission check failed:")
                    violations.forEach { appendLine("  * $it") }
                    appendLine("Check transitive dependencies or update app/manifest-permissions-allowlist.txt together with wiki/Privacy-policy.md and wiki/locale/zh-CN/Privacy-policy-zh-CN.md.")
                }
            )
        }
    }

    private data class Allowlist(
        val permissions: Map<String, Int?>,
        val queries: Set<String>,
    )

    private data class ManifestSnapshot(
        val permissions: Map<String, Int?>,
        val queries: Set<String>,
    )

    private fun parseAllowlist(lines: List<String>): Allowlist {
        val permissions = LinkedHashMap<String, Int?>()
        val queries = LinkedHashSet<String>()

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) {
                continue
            }
            if (line.startsWith(PREFIX_PERMISSION)) {
                val payload = line.removePrefix(PREFIX_PERMISSION)
                val parts = payload.split("|")
                val name = parts[0].trim()
                var maxSdk: Int? = null
                for (i in 1 until parts.size) {
                    val attr = parts[i].trim()
                    if (attr.startsWith(ATTR_MAX_SDK_PREFIX)) {
                        maxSdk = attr.removePrefix(ATTR_MAX_SDK_PREFIX).toIntOrNull()
                    }
                }
                if (name.isNotEmpty()) {
                    permissions[name] = maxSdk
                }
            } else if (
                line.startsWith(PREFIX_QUERY_INTENT) ||
                line.startsWith(PREFIX_QUERY_PACKAGE) ||
                line.startsWith(PREFIX_QUERY_PROVIDER)
            ) {
                queries += line
            }
        }
        return Allowlist(permissions = permissions, queries = queries)
    }

    private fun parseManifest(file: java.io.File): ManifestSnapshot {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }
        val document = factory.newDocumentBuilder().parse(file)
        val root = document.documentElement

        val permissions = LinkedHashMap<String, Int?>()
        for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
            val nodes = root.getElementsByTagName(tag)
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as? Element ?: continue
                val name = element.androidAttr("name") ?: continue
                val maxSdk = element.androidAttr("maxSdkVersion")?.toIntOrNull()
                val existing = permissions[name]
                if (!permissions.containsKey(name)) {
                    permissions[name] = maxSdk
                } else if (existing != null && (maxSdk == null || maxSdk > existing)) {
                    permissions[name] = maxSdk
                }
            }
        }

        val queries = LinkedHashSet<String>()
        val queriesNodes = root.getElementsByTagName("queries")
        for (i in 0 until queriesNodes.length) {
            val queriesEl = queriesNodes.item(i) as? Element ?: continue
            val intentNodes = queriesEl.getElementsByTagName("intent")
            for (j in 0 until intentNodes.length) {
                val intentEl = intentNodes.item(j) as? Element ?: continue
                val actions = mutableListOf<String>()
                val actionNodes = intentEl.getElementsByTagName("action")
                for (k in 0 until actionNodes.length) {
                    val actionName = (actionNodes.item(k) as? Element)?.androidAttr("name")
                    if (!actionName.isNullOrEmpty()) {
                        actions += actionName
                    }
                }
                val categories = mutableListOf<String>()
                val categoryNodes = intentEl.getElementsByTagName("category")
                for (k in 0 until categoryNodes.length) {
                    val categoryName = (categoryNodes.item(k) as? Element)?.androidAttr("name")
                    if (!categoryName.isNullOrEmpty()) {
                        categories += categoryName
                    }
                }
                categories.sort()
                val parts = actions + categories
                if (parts.isNotEmpty()) {
                    queries += PREFIX_QUERY_INTENT + parts.joinToString("|")
                }
            }
            val packageNodes = queriesEl.getElementsByTagName("package")
            for (j in 0 until packageNodes.length) {
                val pkgName = (packageNodes.item(j) as? Element)?.androidAttr("name")
                if (!pkgName.isNullOrEmpty()) {
                    queries += PREFIX_QUERY_PACKAGE + pkgName
                }
            }
            val providerNodes = queriesEl.getElementsByTagName("provider")
            for (j in 0 until providerNodes.length) {
                val authorities = (providerNodes.item(j) as? Element)?.androidAttr("authorities")
                if (!authorities.isNullOrEmpty()) {
                    queries += PREFIX_QUERY_PROVIDER + authorities
                }
            }
        }

        return ManifestSnapshot(permissions = permissions, queries = queries)
    }

    private fun Element.androidAttr(localName: String): String? {
        val nsValue = getAttributeNS(ANDROID_NAMESPACE, localName)
        if (!nsValue.isNullOrEmpty()) {
            return nsValue
        }
        val prefixedValue = getAttribute("android:$localName")
        return prefixedValue.ifEmpty { null }
    }

    companion object Register {

        private const val AGGREGATE_TASK_NAME = "checkReleaseManifestPermissions"
        private const val ALLOWLIST_PATH = "manifest-permissions-allowlist.txt"
        private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
        private const val PREFIX_PERMISSION = "permission:"
        private const val PREFIX_QUERY_INTENT = "query-intent:"
        private const val PREFIX_QUERY_PACKAGE = "query-package:"
        private const val PREFIX_QUERY_PROVIDER = "query-provider:"
        private const val ATTR_MAX_SDK_PREFIX = "maxSdkVersion="

        fun register(project: Project) {
            val components = project.androidAppComponent() ?: return

            val aggregateTask = project.tasks.register(AGGREGATE_TASK_NAME) {
                group = EGG_TASK_GROUP
                description = "Verify merged release manifests against $ALLOWLIST_PATH."
            }

            val allowlist = project.layout.projectDirectory.file(ALLOWLIST_PATH)
            components.onVariants(components.selector().withBuildType("release")) { variant ->
                val taskName = "check${variant.name.capitalized()}ManifestPermissions"
                val variantTask = project.tasks.register<CheckManifestPermissionsTask>(taskName) {
                    group = EGG_TASK_GROUP
                    description = "Verify ${variant.name} merged manifest permissions."
                    mergedManifestFile.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
                    allowlistFile.set(allowlist)
                    reportFile.set(
                        project.layout.buildDirectory.file(
                            "reports/privacy/manifest-permissions-${variant.name}.txt"
                        )
                    )
                }
                aggregateTask.configure {
                    dependsOn(variantTask)
                }
            }

            project.tasks.matching { it.name == "check" }.configureEach {
                dependsOn(aggregateTask)
            }
        }
    }
}
