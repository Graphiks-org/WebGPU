@file:OptIn(ExperimentalWasmJsInterop::class)

package org.graphiks.webgpu.browser.mapper

import org.graphiks.webgpu.GPUQueue
import org.graphiks.webgpu.GPUTextureAspect
import org.graphiks.webgpu.bindings.WGPUQueue
import org.graphiks.webgpu.bindings.WGPUTexture
import org.graphiks.webgpu.browser.CopyExternalImageSourceInfo
import org.graphiks.webgpu.browser.Queue
import org.graphiks.webgpu.browser.Texture
import org.graphiks.webgpu.browser.copyExternalImageToTexture
import org.graphiks.webgpu.descriptors.Extent3D
import org.graphiks.webgpu.descriptors.Origin3D
import org.graphiks.webgpu.descriptors.TexelCopyTextureInfo
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.JsArray
import kotlin.js.JsNumber
import kotlin.js.js
import kotlin.js.toInt
import kotlin.js.toJsArray
import kotlin.js.unsafeCast
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// js(code) is only admitted in the body of a top-level function on Kotlin/Wasm, hence the helpers
// below; each one names its parameters in the code string, so they must keep a single parameter.

private fun emptyJsObject(): JsAny = js("({ })")

/** A raw queue handle which records every copyExternalImageToTexture call it receives. */
private fun recordingQueueHandle(): WGPUQueue =
    js("({ calls: [], copyExternalImageToTexture: function (source, destination, copySize) { this.calls.push({ source: source, destination: destination, copySize: copySize }); } })")

private fun recordedCallCount(handle: WGPUQueue): JsNumber = js("handle.calls.length")

private fun firstRecordedField(handle: WGPUQueue, field: String): JsAny? =
    js("handle.calls[0][field] === undefined ? null : handle.calls[0][field]")

private fun fieldOf(record: JsAny, name: String): JsAny? = js("record[name] === undefined ? null : record[name]")

private fun hasOwnProperty(record: JsAny, name: String): Boolean = js("Object.prototype.hasOwnProperty.call(record, name)")

private fun isTruthy(value: JsAny): Boolean = js("Boolean(value)")

private fun sameReference(pair: JsArray<JsAny>): Boolean = js("pair[0] === pair[1]")

private fun areSame(left: JsAny, right: JsAny): Boolean = sameReference(arrayOf(left, right).toJsArray())

private fun destination(texture: Texture, aspect: GPUTextureAspect = GPUTextureAspect.All): TexelCopyTextureInfo = TexelCopyTextureInfo(
    texture = texture,
    mipLevel = 2u,
    origin = Origin3D(3u, 4u, 5u),
    aspect = aspect,
)

class CopyExternalImageMappingTest {

    @Test
    fun source_forwards_the_image_with_default_options() {
        val image = emptyJsObject()
        val mapped = map(CopyExternalImageSourceInfo(source = image))

        assertTrue(areSame(image, mapped.source))
        assertEquals(0, mapped.origin.x.toInt())
        assertEquals(0, mapped.origin.y.toInt())
        assertFalse(mapped.flipY)
    }

    @Test
    fun source_forwards_origin_and_flip() {
        val mapped = map(
            CopyExternalImageSourceInfo(source = emptyJsObject(), originX = 3u, originY = 4u, flipY = true)
        )

        assertEquals(3, mapped.origin.x.toInt())
        assertEquals(4, mapped.origin.y.toInt())
        assertTrue(mapped.flipY)
    }

    @Test
    fun destination_forwards_texture_mip_level_origin_and_aspect() {
        val handle = emptyJsObject().unsafeCast<WGPUTexture>()
        val mapped = mapExternalImageDestination(
            destination(Texture.wrapBorrowed(handle), aspect = GPUTextureAspect.DepthOnly)
        )

        assertTrue(areSame(handle, mapped.texture))
        assertEquals(2, mapped.mipLevel.toInt())
        assertEquals(3, mapped.origin.x.toInt())
        assertEquals(4, mapped.origin.y.toInt())
        assertEquals(5, mapped.origin.z.toInt())
        assertEquals("depth-only", mapped.aspect)
    }

    @Test
    fun destination_leaves_color_space_and_alpha_mode_to_the_browser_defaults() {
        val mapped = mapExternalImageDestination(destination(Texture.wrapBorrowed(emptyJsObject().unsafeCast<WGPUTexture>())))

        assertFalse(hasOwnProperty(mapped, "colorSpace"))
        assertFalse(hasOwnProperty(mapped, "premultipliedAlpha"))
    }

    @Test
    fun queue_forwards_mapped_source_destination_and_size_to_the_handle() {
        val handle = recordingQueueHandle()
        val queue: GPUQueue = Queue(handle)
        val image = emptyJsObject()
        val textureHandle = emptyJsObject().unsafeCast<WGPUTexture>()

        queue.copyExternalImageToTexture(
            source = CopyExternalImageSourceInfo(source = image, originX = 1u, flipY = true),
            destination = destination(Texture.wrapBorrowed(textureHandle), aspect = GPUTextureAspect.DepthOnly),
            copySize = Extent3D(64u, 32u, 1u),
        )

        assertEquals(1, recordedCallCount(handle).toInt())
        val source = firstRecordedField(handle, "source")!!
        assertTrue(areSame(image, fieldOf(source, "source")!!))
        assertEquals(1, fieldOf(fieldOf(source, "origin")!!, "x")!!.unsafeCast<JsNumber>().toInt())
        assertTrue(isTruthy(fieldOf(source, "flipY")!!))
        val destination = firstRecordedField(handle, "destination")!!
        assertTrue(areSame(textureHandle, fieldOf(destination, "texture")!!))
        assertEquals(2, fieldOf(destination, "mipLevel")!!.unsafeCast<JsNumber>().toInt())
        assertEquals("depth-only", fieldOf(destination, "aspect").toString())
        val copySize = firstRecordedField(handle, "copySize")!!
        assertEquals(64, fieldOf(copySize, "width")!!.unsafeCast<JsNumber>().toInt())
        assertEquals(32, fieldOf(copySize, "height")!!.unsafeCast<JsNumber>().toInt())
    }
}
