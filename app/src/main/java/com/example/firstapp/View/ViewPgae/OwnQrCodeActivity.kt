package com.example.firstapp.View.ViewPgae

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.example.firstapp.Service.ResponseInstance
import com.example.firstapp.databinding.ActivityOwnQrCodeBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class OwnQrCodeActivity : AppCompatActivity() {
    private val binding by lazy { ActivityOwnQrCodeBinding.inflate(layoutInflater) }
    private var isKhrSelected = false

    private var accountName: String = ""
    private var accNumberKhr: String = "012976455"
    private var accNumberUsd: String = "012976455"
    private var setAmountValue: Double? = null

    private var currentQrBitmap: Bitmap? = null

    companion object {
        private const val EXCHANGE_RATE = 4100.0 // 1 USD = 4100 KHR
    }

    private val setAmountLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val amtVal = data?.getDoubleExtra("amount_val", 0.0) ?: 0.0
            val isKhr = data?.getBooleanExtra("isKhr", isKhrSelected) ?: isKhrSelected
            isKhrSelected = isKhr
            setAmountValue = if (amtVal > 0) amtVal else null
            updateSelectionState()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        loadUserData()
        binding.backFromQr.setOnClickListener {
            finish()
        }
        binding.btnAccountUsd.setOnClickListener {
            if (isKhrSelected) {
                isKhrSelected = false
                if (setAmountValue != null && setAmountValue!! > 0) {
                    setAmountValue = setAmountValue!! / EXCHANGE_RATE
                }
                updateSelectionState()
            }
        }
        binding.btnAccountKhr.setOnClickListener {
            if (!isKhrSelected) {
                isKhrSelected = true
                if (setAmountValue != null && setAmountValue!! > 0) {
                    setAmountValue = setAmountValue!! * EXCHANGE_RATE
                }
                updateSelectionState()
            }
        }
        binding.btnSetAmount.setOnClickListener {
            val intent = Intent(this, SetAmountActivity::class.java).apply {
                putExtra("isKhr", isKhrSelected)
                putExtra("accountKhr", accNumberKhr)
                putExtra("accountUsd", accNumberUsd)
                setAmountValue?.let { putExtra("currentAmount", it) }
            }
            setAmountLauncher.launch(intent)
        }

        binding.btnSaveQr.setOnClickListener {
            saveQrCodeToGallery()
        }

        binding.btnScreenshot.setOnClickListener {
            captureAndSaveScreenshot()
        }

        binding.btnShareLink.setOnClickListener {
            shareAccountLink()
        }
    }

    private fun loadUserData() {
        val transferPref = getSharedPreferences("Transfer", MODE_PRIVATE)
        val signInPref = getSharedPreferences("SingIN", MODE_PRIVATE)

        val userId = signInPref.getInt("userId", 0)
        val username = signInPref.getString("username", null)
            ?: signInPref.getString("fullName", null)
            ?: signInPref.getString("useremail", null)
            ?: "User"

        val savedName = transferPref.getString("account_name", username) ?: username
        val savedKhr = transferPref.getString("account_khr", null)
        val savedUsd = transferPref.getString("account_usd", null)

        accountName = savedName
        accNumberKhr = savedKhr ?: if (userId > 0) "ACC-KHR-$userId" else "012976455"
        accNumberUsd = savedUsd ?: if (userId > 0) "ACC-USD-$userId" else "012976455"

        binding.txtAccountNumUsd.text = accNumberUsd
        binding.txtAccountNumKhr.text = accNumberKhr

        updateSelectionState()

        lifecycleScope.launch {
            try {
                val rawToken = signInPref.getString("token", null)
                val authHeader = if (!rawToken.isNullOrEmpty()) "Bearer $rawToken" else null

                if (userId > 0) {
                    val response = ResponseInstance.api.getUserAccounts(userId, authHeader)
                    if (response.isSuccessful && response.body()?.user != null) {
                        val userDetail = response.body()?.user
                        val name = userDetail?.fullName ?: userDetail?.username ?: username
                        val accounts = userDetail?.accounts ?: emptyList()

                        val khrAccount = accounts.firstOrNull { it.currency.equals("KHR", ignoreCase = true) }?.accountNumber
                            ?: "ACC-KHR-$userId"
                        val usdAccount = accounts.firstOrNull { it.currency.equals("USD", ignoreCase = true) }?.accountNumber
                            ?: "ACC-USD-$userId"

                        accountName = name
                        accNumberKhr = khrAccount
                        accNumberUsd = usdAccount

                        transferPref.edit {
                            putString("account_name", name)
                            putString("account_khr", khrAccount)
                            putString("account_usd", usdAccount)
                        }

                        binding.txtAccountNumUsd.text = accNumberUsd
                        binding.txtAccountNumKhr.text = accNumberKhr
                        updateSelectionState()
                        Log.d("OwnQrCodeActivity", "Updated user details for userId $userId: Name=$name, KHR=$khrAccount, USD=$usdAccount")
                    }
                }
            } catch (e: Exception) {
                Log.e("OwnQrCodeActivity", "Error loading user accounts: ${e.message}", e)
            }
        }
    }
    private fun updateSelectionState() {
        val usdFormatter = DecimalFormat("#,##0.00")
        val khrFormatter = DecimalFormat("#,##0")

        if (isKhrSelected) {
            binding.txtCenterBadge.text = "៛"
            val amtText = if (setAmountValue != null && setAmountValue!! > 0) {
                khrFormatter.format(setAmountValue)
            } else {
                "0"
            }
            binding.txtDisplayAmount.text = "៛ $amtText"

            setDotActive(binding.dotKhr, binding.dotUsd)

            val payload = if (setAmountValue != null && setAmountValue!! > 0) {
                "$accNumberKhr:${setAmountValue!!.toLong()}"
            } else {
                accNumberKhr
            }
            generateAndDisplayQr(payload)
        } else {
            binding.txtCenterBadge.text = "$"
            val amtText = if (setAmountValue != null && setAmountValue!! > 0) {
                usdFormatter.format(setAmountValue)
            } else {
                "0.00"
            }
            binding.txtDisplayAmount.text = "$ $amtText"

            setDotActive(binding.dotUsd, binding.dotKhr)

            val payload = if (setAmountValue != null && setAmountValue!! > 0) {
                val formattedUsd = usdFormatter.format(setAmountValue)
                "$accNumberUsd:$formattedUsd"
            } else {
                accNumberUsd
            }
            generateAndDisplayQr(payload)
        }
    }

    private fun setDotActive(activeDot: View, inactiveDot: View) {
        val activeParams = activeDot.layoutParams
        activeParams.width = (24 * resources.displayMetrics.density).toInt()
        activeDot.layoutParams = activeParams
        activeDot.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#0D9488"))

        val inactiveParams = inactiveDot.layoutParams
        inactiveParams.width = (6 * resources.displayMetrics.density).toInt()
        inactiveDot.layoutParams = inactiveParams
        inactiveDot.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#CBD5E1"))
    }

    private fun generateAndDisplayQr(content: String) {
        if (content.isEmpty()) return
        val bitmap = generateQrCode(content, 512, 512)
        if (bitmap != null) {
            currentQrBitmap = bitmap
            binding.imgQrCode.setImageBitmap(bitmap)
        } else {
            Toast.makeText(this, "មិនអាចបង្កើត QR Code បានទេ", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateQrCode(text: String, width: Int, height: Int): Bitmap? {
        return try {
            val writer = QRCodeWriter()
            val bitMatrix: BitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, width, height)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveQrCodeToGallery() {
        val bitmap = currentQrBitmap ?: return
        try {
            val filename = "QR_${System.currentTimeMillis()}.png"
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/FirstApp")
                }
            }
            val resolver = contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                Toast.makeText(this, "បានរក្សាទុក QR Code ក្នុង Gallery!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("OwnQrCodeActivity", "Error saving QR code", e)
            Toast.makeText(this, "មិនអាចរក្សាទុក QR Code បានទេ: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun captureAndSaveScreenshot() {
        try {
            val rootView = window.decorView.rootView
            rootView.isDrawingCacheEnabled = true
            val bitmap = Bitmap.createBitmap(rootView.drawingCache)
            rootView.isDrawingCacheEnabled = false

            val filename = "Screenshot_${System.currentTimeMillis()}.png"
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Screenshots")
                }
            }
            val resolver = contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                Toast.makeText(this, "បានថតរូបភាពអេក្រង់ (Screenshot Saved!)", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("OwnQrCodeActivity", "Error taking screenshot", e)
            Toast.makeText(this, "Screenshot Failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareAccountLink() {
        val currentAcc = if (isKhrSelected) accNumberKhr else accNumberUsd
        val amtInfo = if (setAmountValue != null && setAmountValue!! > 0) {
            " (Amount: ${if (isKhrSelected) "៛" else "$"}$setAmountValue)"
        } else ""
        val shareText = "Account Name: $accountName\nAccount Number: $currentAcc$amtInfo"
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, null)
        startActivity(shareIntent)
    }
}
