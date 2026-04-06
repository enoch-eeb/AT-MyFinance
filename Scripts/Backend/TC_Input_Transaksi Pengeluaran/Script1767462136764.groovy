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

import com.kms.katalon.core.util.KeywordUtil
import java.text.SimpleDateFormat
import groovy.json.JsonSlurper
import com.kms.katalon.core.configuration.RunConfiguration
import org.apache.commons.lang.RandomStringUtils 

String projectDir = RunConfiguration.getProjectDir()
String jsonAcc = projectDir + '/dataJSON/account.json'
def dataAcc = new JsonSlurper().parse(new File(jsonAcc))
def emailAdmin = dataAcc.email

//pre-condition login & get cookie
WebUI.callTestCase(findTestCase('Backend/TC_Get_Cookie'), [:], FailureHandling.STOP_ON_FAILURE)

//step 1: ambil dynamic user id by email dari db
int userId = CustomKeywords.'com.myfinance.utils.DatabaseHelper.getUserIdByEmail'(emailAdmin)
println "User ID ditemukan: " + userId

//step 2: ambil saldo awal user tersebut
BigDecimal saldoAwal = CustomKeywords.'com.myfinance.utils.DatabaseHelper.getSaldoUser'(userId)
println "Saldo Awal DB: " + saldoAwal

//step 3: setup data wallet dari json
def listWallet = new JsonSlurper().parse(new File(projectDir + '/dataJSON/wallets.json'))
def targetWallet = listWallet[0]
println "Wallet ID dari JSON: " + targetWallet.id

//step 4: setup data kategori dari json
def listKategori = new JsonSlurper().parse(new File(projectDir + '/dataJSON/categories.json'))
def targetKategori = listKategori[0] 

//step 5: setup data transaksi dengan nilai dinamis
String todaysDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date())
String nominalStr = "1" + RandomStringUtils.randomNumeric(4) 
BigDecimal nominalDec = new BigDecimal(nominalStr)
String dynamicTitle = "auto test " + RandomStringUtils.randomAlphabetic(5)

//step 6: eksekusi api input transaksi dengan tambahan payment_method_id
def response = WS.sendRequest(findTestObject('Backend/Transaction/POST_InputTransaksi', [
    ('title')             : dynamicTitle,
    ('amount')            : nominalStr,
    ('date')              : todaysDate,
    ('category_id')       : targetKategori.id.toString(),
    ('payment_method_id') : targetWallet.id.toString(),
    ('description')       : "auto check balance dengan id dinamis",
    ('cookieVal')         : GlobalVariable.session_cookie
]))

//step 7: validasi respon api
WS.verifyResponseStatusCode(response, 201)

def responseBody = new JsonSlurper().parseText(response.getResponseBodyContent())

//validasi json dari properti meta
if (responseBody.meta == null || responseBody.meta.status != 'success') {
    String errorMsg = responseBody.meta != null ? responseBody.meta.message : "respons tidak valid"
    KeywordUtil.markFailedAndStop("api transaksi gagal. pesan: " + errorMsg)
}

println "transaksi berhasil dengan id: " + responseBody.data.id

//step 8: ambil saldo akhir user tersebut
BigDecimal saldoAkhir = CustomKeywords.'com.myfinance.utils.DatabaseHelper.getSaldoUser'(userId)
println "Saldo Akhir DB: " + saldoAkhir

//step 9: validasi perhitungan
BigDecimal saldoExpected = saldoAwal.subtract(nominalDec)

if (saldoAkhir.compareTo(saldoExpected) == 0) {
    println "Saldo Akhir Seharusnya : " + saldoExpected
    println "PASSED: Saldo Valid untuk User ID " + userId
} else {
    KeywordUtil.markFailedAndStop("FAILED: Saldo Tidak Sesuai! Harusnya: " + saldoExpected + ", Aktual: " + saldoAkhir)
}