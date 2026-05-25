package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("KBC Urdu", appName)

    try {
      val options = android.graphics.BitmapFactory.Options().apply {
        inJustDecodeBounds = true
      }
      android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.kbc_logo_1779731788110, options)
      println("Image width: ${options.outWidth}, height: ${options.outHeight}, type: ${options.outMimeType}")
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
