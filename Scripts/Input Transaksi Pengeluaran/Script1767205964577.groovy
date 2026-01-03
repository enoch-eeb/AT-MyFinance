import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import internal.GlobalVariable as GlobalVariable
// TAMBAHAN IMPORT PENTING:
import com.kms.katalon.core.util.KeywordUtil 

// --- STEP 1: LOGIN ---
WebUI.callTestCase(findTestCase('Test Cases/Login Flow'), [:], FailureHandling.STOP_ON_FAILURE)

// Tunggu dashboard stabil
WebUI.delay(5)

// --- STEP 2: CEK SALDO AWAL ---
def objSaldo = findTestObject('Object Repository/Frontend/Dashboard/txt_Saldo')
def objMata  = findTestObject('Object Repository/Frontend/Dashboard/btn_ToogleSaldo')
String rawText = WebUI.getText(objSaldo)

// PERBAIKAN 1: Deklarasi variabel dulu, baru di-print
int saldoAwal = 0 
println "Cek kondisi teks awal di layar: " + rawText

try {
    // KITA COBA PAKSA UBAH JADI ANGKA
    saldoAwal = rawText.replace('Rp', '').replace('.', '').replace(' ', '').trim().toInteger()
    println "Aman bos. Saldo sudah terbuka: " + saldoAwal

} catch (NumberFormatException e) {
    // --- BLOK INI CUMA JALAN KALAU SALDO MASIH DISENSOR ---
    println "Wah, saldo disensor (Bintang/Hidden). Robot klik tombol mata dulu..."
    
    // 1. Klik tombol mata
    WebUI.click(objMata)
    
    // 2. Tunggu sebentar biar animasinya kelar
    WebUI.delay(1)
    
    // 3. Ambil ulang teksnya
    rawText = WebUI.getText(objSaldo)
    
    // 4. Konversi lagi jadi angka
    saldoAwal = rawText.replace('Rp', '').replace('.', '').replace(' ', '').trim().toInteger()
    
    println "Sukses buka sensor! Saldo sekarang: " + saldoAwal
}


// --- STEP 3: LAKUKAN TRANSAKSI ---

// Tentukan nominal pengeluaran
int nominalPengeluaran = 50000

WebUI.click(findTestObject('Object Repository/Frontend/Dashboard/btn_TambahTransaksi'))

// Tunggu form muncul
WebUI.delay(1) 

WebUI.setText(findTestObject('Object Repository/Frontend/Transaksi/input_Judul'), 'Kopi Testing')

WebUI.setText(findTestObject('Object Repository/Frontend/Transaksi/input_Nominal'), nominalPengeluaran.toString())

// Buka Dropdown
WebUI.click(findTestObject('Object Repository/Frontend/Transaksi/input_Kategori'))
WebUI.delay(1)

// Pilih Opsi (Pastikan objek ini sudah dibuat manual/spy)
WebUI.click(findTestObject('Object Repository/Frontend/Transaksi/option_MakanMinum'))

WebUI.setText(findTestObject('Object Repository/Frontend/Transaksi/input_Keterangan'), 'Beli Kopi Testing')

// Simpan
WebUI.click(findTestObject('Object Repository/Frontend/Transaksi/btn_Simpan'))

// Tunggu proses simpan selesai
WebUI.delay(5) // 10 detik kelamaan, 5 biasanya cukup. Tapi kalau server lambat, 10 gapapa.

// Balik ke Dashboard buat cek saldo update
WebUI.click(findTestObject('Object Repository/Frontend/Sidebar/Dashboard'))

// Tunggu dashboard loading
WebUI.delay(2)


// --- STEP 4: VALIDASI MATEMATIKA ---

// Ambil Saldo Akhir
WebUI.click(objMata)
String textSaldoAkhir = WebUI.getText(findTestObject('Object Repository/Frontend/Dashboard/txt_Saldo'))

// Bersihkan format
def saldoAkhir = textSaldoAkhir.replace('Rp', '').replace('.', '').replace(' ', '').toInteger()
println "Saldo Akhir Terdeteksi: " + saldoAkhir

// Hitung manual
def saldoSeharusnya = saldoAwal - nominalPengeluaran

// Bandingkan
if (saldoAkhir == saldoSeharusnya) {
    println "PASSED: Perhitungan Saldo Benar! (" + saldoAwal + " - " + nominalPengeluaran + " = " + saldoAkhir + ")"
} else {
    // Ini butuh import KeywordUtil di paling atas biar gak error
    KeywordUtil.markFailed("FAILED: Saldo ngaco! Harusnya: " + saldoSeharusnya + ", tapi di layar: " + saldoAkhir)
}