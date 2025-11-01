package com.github.folicore.ijfilesearcherplugin

import com.intellij.ide.highlighter.XmlFileType
import com.intellij.openapi.components.service
import com.intellij.psi.xml.XmlFile
import com.intellij.testFramework.TestDataPath
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.PsiErrorElementUtil
import com.github.folicore.ijfilesearcherplugin.services.MyProjectService
import kotlinx.coroutines.runBlocking
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.Path
import kotlin.io.path.absolute
import kotlin.io.path.isRegularFile

@TestDataPath("\$CONTENT_ROOT/src/test/testData")
class MyPluginTest : BasePlatformTestCase() {
    override fun getTestDataPath() = "src/test/testData/"
    private fun relPath(path: String) = "${testDataPath}/${path}"

    fun testFilesFound() {
        val toFind = mutableSetOf<Path>(
            Path.of(relPath("findFiles/file0.txt")),
            Path.of(relPath("findFiles/file1.txt")),
            Path.of(relPath("findFiles/dir0/file00.cpp")),
            Path.of(relPath("findFiles/dir0/file00.h")),
            Path.of(relPath("findFiles/dir0/file01.md")),
        )
        for (file in toFind) assert(file.isRegularFile())

        runBlocking {
            searchForRegularFiles(Path.of(relPath("findFiles"))).collect { fileFound ->
                assert(toFind.remove(fileFound))
            }
        }

        assert(toFind.isEmpty())
    }

    fun testSearchSingleFileAaaa() {
        val file = Path.of(relPath("searchSingleFile.txt")).apply { assert(this.isRegularFile()) }

        val toFind = mutableSetOf<Occurrence>(
            Occurrence(file, 2, 1),
            Occurrence(file, 2, 2),
            Occurrence(file, 2, 3),
        )

        runBlocking {
            searchForTextOccurrencesInFile("aaaa", file).collect { occurrence ->
                assert(toFind.remove(occurrence))
            }
        }

        assert(toFind.isEmpty())
    }

    fun testSearchSingleFileAbab() {
        val file = Path.of(relPath("searchSingleFile.txt"))
        assert(file.isRegularFile())

        val toFind = mutableSetOf<Occurrence>(
            Occurrence(file, 1, 1),
            Occurrence(file, 1, 3),
            Occurrence(file, 3, 1),
            Occurrence(file, 3, 3),
        )

        runBlocking {
            searchForTextOccurrencesInFile("abab", file).collect { occurrence ->
                assert(toFind.remove(occurrence))
            }
        }

        assert(toFind.isEmpty())
    }

    fun testSearchSingleFileOdysseus() {
        val file = Path.of(relPath("searchSingleFile.txt")).apply { assert(this.isRegularFile()) }

        runBlocking {
            searchForTextOccurrencesInFile("Odysseus", file).collect {
                fail()
            }
        }
    }

    fun testSearchManyFiles() {
        val file0  = Path.of(relPath("findInFiles/file0.txt")).apply { assert(this.isRegularFile()) }
        val file00 = Path.of(relPath("findInFiles/dir0/file00.txt")).apply { assert(this.isRegularFile()) }
        val file02 = Path.of(relPath("findInFiles/dir0/file02.txt")).apply { assert(this.isRegularFile()) }

        val toFind = mutableSetOf<Occurrence>(
            Occurrence(file0, 1, 1),
            Occurrence(file0, 3, 5),
            Occurrence(file0, 5, 5),

            Occurrence(file00, 1, 1),
            Occurrence(file00, 1, 12),
            Occurrence(file00, 1, 24),
            Occurrence(file00, 2, 1),
            Occurrence(file00, 2, 27),

            Occurrence(file02, 2, 4),
        )

        runBlocking {
            searchForTextOccurrences("println(", Path.of(relPath("findInFiles"))).collect { occurrence ->
                assert(toFind.remove(occurrence))
            }
        }

        assert(toFind.isEmpty())
    }
}
