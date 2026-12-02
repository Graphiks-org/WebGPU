@file:OptIn(ExperimentalWasmJsInterop::class)

package org.graphiks.webgpu.browser.mapper

import org.graphiks.webgpu.bindings.WGPUCopyExternalImageSourceInfo
import org.graphiks.webgpu.bindings.WGPUOrigin2D
import org.graphiks.webgpu.bindings.asJsNumber
import org.graphiks.webgpu.bindings.createJsObject
import org.graphiks.webgpu.browser.CopyExternalImageSourceInfo
import kotlin.js.ExperimentalWasmJsInterop

internal fun map(input: CopyExternalImageSourceInfo): WGPUCopyExternalImageSourceInfo =
    createJsObject<WGPUCopyExternalImageSourceInfo>().apply {
        source = input.source
        origin = createJsObject<WGPUOrigin2D>().apply {
            x = input.originX.asJsNumber()
            y = input.originY.asJsNumber()
        }
        flipY = input.flipY
    }
