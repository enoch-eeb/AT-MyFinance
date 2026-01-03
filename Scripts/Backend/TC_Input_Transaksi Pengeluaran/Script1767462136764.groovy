import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testdata.TestDataFactory.findTestData
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testobject.ObjectRepository.findWindowsObject
import com.kms.katalon.core.checkpoint.Checkpoint as Checkpoint
import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.testcase.TestCase as TestCase
import com.kms.katalon.core.testdata.TestData as TestData
import com.kms.katalon.core.testng.keyword.TestNGBuiltinKeywords as TestNGKW
import com.kms.katalon.core.testobject.TestObject as TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.windows.keyword.WindowsBuiltinKeywords as Windows
import internal.GlobalVariable as GlobalVariable
import org.openqa.selenium.Keys as Keys

import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable as GlobalVariable
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import java.text.SimpleDateFormat
import groovy.json.JsonSlurper
import com.kms.katalon.core.configuration.RunConfiguration

String projectDir = RunConfiguration.getProjectDir()
String jsonAcc = projectDir + '/dataJSON/account.json'
def dataAcc = new JsonSlurper().parse(new File(jsonAcc))
def emailAdmin= dataAcc.email

//pre-condition login & get cookie
//note: pastikan tc_get_cookie menggunakan email yang sama atau diparameterisasi
WebUI.callTestCase(findTestCase('Backend/TC_Get_Cookie'), [:], FailureHandling.STOP_ON_FAILURE)

//step 1: ambil dynamic user id by email dari db
int userId = CustomKeywords.'com.myfinance.utils.DatabaseHelper.getUserIdByEmail'(emailAdmin)
println "User ID ditemukan: " + userId

//step 2: ambil saldo awal user tersebut
BigDecimal saldoAwal = CustomKeywords.'com.myfinance.utils.DatabaseHelper.getSaldoUser'(userId)
println "Saldo Awal DB: " + saldoAwal

//step 3: setup data kategori dari json
def listKategori = new JsonSlurper().parse(new File(projectDir + '/dataJSON/categories.json'))
def targetKategori = listKategori[0] //makan & minum

//step 4: setup data transaksi
String todaysDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date())
String nominalStr = "50000"
BigDecimal nominalDec = new BigDecimal(nominalStr)

//step 5: eksekusi api input transaksi
def response = WS.sendRequest(findTestObject('Backend/Transaction/POST_InputTransaksi', [
    ('title')       : "AT Pengeluaran",
    ('amount')      : nominalStr,
    ('date')        : todaysDate,
    ('category_id') : targetKategori.id.toString(),
    ('description') : "Auto Check Balance with Dynamic ID",
    ('cookieVal')   : GlobalVariable.session_cookie
]))

//step 6: validasi respon api
WS.verifyResponseStatusCode(response, 302)

def headers = response.getHeaderFields()
def locHeader = headers.get('Location')
String redirectUrl = (locHeader != null && !locHeader.isEmpty()) ? locHeader.get(0) : ""

if (!redirectUrl.contains('success=')) {
    String errorDecoded = URLDecoder.decode(redirectUrl, "UTF-8")
    KeywordUtil.markFailedAndStop("API Transaksi Gagal. Redirect: " + errorDecoded)
}

//step 7: ambil saldo akhir user tersebut
BigDecimal saldoAkhir = CustomKeywords.'com.myfinance.utils.DatabaseHelper.getSaldoUser'(userId)
println "Saldo Akhir DB: " + saldoAkhir

//step 8: validasi perhitungan
BigDecimal saldoExpected = saldoAwal.subtract(nominalDec)

if (saldoAkhir.compareTo(saldoExpected) == 0) {
	println "Saldo Akhir Seharusnya : " + saldoExpected
    println "PASSED: Saldo Valid untuk User ID " + userId
	
} else {
    KeywordUtil.markFailedAndStop("FAILED: Saldo Tidak Sesuai! Harusnya: " + saldoExpected + ", Aktual: " + saldoAkhir)
}