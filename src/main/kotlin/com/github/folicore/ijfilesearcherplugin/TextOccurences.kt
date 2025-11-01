package com.github.folicore.ijfilesearcherplugin

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import java.nio.charset.MalformedInputException
import java.nio.file.Path
import kotlin.io.path.forEachLine
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.text.indexOf

data class Occurrence (
    val file: Path,
    val line: Int,
    val offset: Int,
) {
    @Override
    override fun toString(): String {
        return "${file}: ${line}:${offset}"
    }
}

fun searchForRegularFiles(
    path: Path,
    maxDepth: Int = Int.MAX_VALUE
): Flow<Path> {
    if (path.isRegularFile()) return flow { emit(path) }
    else if (path.isDirectory()) {
        if (maxDepth <= 0) return flow {}

        val flowList = path.listDirectoryEntries().map { searchForRegularFiles(it, maxDepth - 1) }
        return (merge(*flowList.toTypedArray()))
    }
    else return flow {}
}

fun searchForTextOccurrencesInFile(
    stringToSearch: String,
    file: Path,
): Flow<Occurrence> = flow {
    try {
        var line = 1
        file.forEachLine() {
            var searchFrom = 0;
            while (true) {
                val indexOf = it.indexOf(stringToSearch, searchFrom)
                if (indexOf != -1) {
                    //delay(800) // uncomment for empirical concurrency testing
                    emit(Occurrence(file, line, indexOf + 1))
                    searchFrom = indexOf + 1
                } else {
                    break
                }
            }
            line++;
        }
    } catch (e: MalformedInputException) {
        // ignore file
    }
}

fun searchForTextOccurrences(
    stringToSearch: String,
    directory: Path,
): Flow<Occurrence> = channelFlow {
    val files = searchForRegularFiles(directory)

    files.collect {
        launch {
            searchForTextOccurrencesInFile(stringToSearch, it).collect {
                send(it)
            }
        }
    }
}