@file:OptIn(ExperimentalRoborazziApi::class, InternalRoborazziApi::class)

package com.example.radioapp.core.screenshottesting

import com.github.takahirom.roborazzi.AndroidComposePreviewTester
import com.github.takahirom.roborazzi.ComposePreviewTester
import com.github.takahirom.roborazzi.ComposePreviewTester.TestParameter.JUnit4TestParameter.AndroidPreviewJUnit4TestParameter
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.InternalRoborazziApi

class FunctionNameComposePreviewTester :
    ComposePreviewTester<AndroidPreviewJUnit4TestParameter> by AndroidComposePreviewTester(FunctionNameCapturer)

private object FunctionNameCapturer : AndroidComposePreviewTester.Capturer {
    private val default = AndroidComposePreviewTester.DefaultCapturer()

    override fun capture(parameter: AndroidComposePreviewTester.CaptureParameter) {
        val directory = parameter.filePath.substringBeforeLast('/', missingDelimiterValue = "")
        val previewName = parameter.preview.previewInfo.name
        val fileName = if (previewName.isNotEmpty()) {
            "${parameter.preview.methodName}_$previewName.png"
        } else {
            parameter.filePath.substringAfterLast('/').removePrefix("${parameter.preview.declaringClass}.")
        }
        val folder = folderOf(parameter.preview.declaringClass)
        val filePath = listOf(directory, folder, fileName).filter { it.isNotEmpty() }.joinToString("/")
        default.capture(parameter.copy(filePath = filePath))
    }

    private fun folderOf(declaringClass: String): String {
        val lastPackage = declaringClass.substringBeforeLast('.', missingDelimiterValue = "").substringAfterLast('.')
        return FOLDERS[lastPackage].orEmpty()
    }

    private val FOLDERS = mapOf(
        "atom" to "atoms",
        "molecule" to "molecules",
        "component" to "components",
        "screen" to "screens",
    )
}
