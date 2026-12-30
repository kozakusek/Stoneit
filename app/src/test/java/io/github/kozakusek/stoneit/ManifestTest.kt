package io.github.kozakusek.stoneit

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Reads the final manifests, which include whatever the libraries add. */
class ManifestTest {
    private val manifests = System.getProperty("stoneit.mergedManifests").orEmpty()
        .split(File.pathSeparator).filter { it.isNotEmpty() }.map(::File)

    @Test
    fun `debug and release manifests are both checked`() {
        assertEquals(manifests.toString(), 2, manifests.size)
    }

    @Test
    fun `no build asks for internet access`() {
        manifests.forEach { file ->
            val permissions = permissionsIn(file)
            assertFalse("$file: $permissions", "android.permission.INTERNET" in permissions)
        }
    }

    private fun permissionsIn(file: File): List<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        return listOf("uses-permission", "uses-permission-sdk-23").flatMap { tag ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { nodes.item(it).attributes.getNamedItem("android:name").nodeValue }
        }
    }
}
