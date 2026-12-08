@file:OptIn(ExperimentalWasmJsInterop::class)

package org.graphiks.webgpu.browser.mapper

import org.graphiks.webgpu.GPUTexelCopyTextureInfo
import org.graphiks.webgpu.bindings.WGPUCopyExternalImageDestInfo
import org.graphiks.webgpu.bindings.createJsObject
import kotlin.js.ExperimentalWasmJsInterop

/** The destination of an external image copy: the usual texel-copy record, its color space and alpha mode left to the browser defaults. */
internal fun mapExternalImageDestination(input: GPUTexelCopyTextureInfo): WGPUCopyExternalImageDestInfo =
    createJsObject<WGPUCopyExternalImageDestInfo>().fillTexelCopy(input)
