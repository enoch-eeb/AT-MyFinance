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

import groovy.json.JsonSlurper
import com.kms.katalon.core.configuration.RunConfiguration

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable as GlobalVariable

String projectDir = RunConfiguration.getProjectDir()
String jsonFile = projectDir + '/dataJSON/account.json'
def dataAcc = new JsonSlurper().parse(new File(jsonFile))
def emailAcc = dataAcc.email
def passAcc = dataAcc.password

//set credential admin
def emailAdmin = emailAcc
def passAdmin = passAcc

//kirim request login dengan parameter
def response = WS.sendRequest(findTestObject('Backend/Auth/POST_Login', [
    ('email')    : emailAdmin,
    ('password') : passAdmin
]))

//verifikasi status code 302 redirect
WS.verifyResponseStatusCode(response, 302)

//ambil semua header response
def allHeaders = response.getHeaderFields()

//cek lokasi redirect manual tanpa parsing json
def locationList = allHeaders.get('Location')
def redirectLocation = (locationList != null && !locationList.isEmpty()) ? locationList.get(0) : ''

println "Redirect Location: " + redirectLocation

//validasi arah redirect harus ke dashboard
if (!redirectLocation.toString().contains('/dashboard')) {
    KeywordUtil.markFailedAndStop("GAGAL LOGIN: Redirect ke " + redirectLocation)
}

//ambil cookie dari header set-cookie
def cookieList = allHeaders.get('Set-Cookie')

if (cookieList != null && cookieList.size() > 0) {
    //bersihkan format cookie ambil id saja
    String rawCookie = cookieList.get(0)
    String cleanCookie = rawCookie.split(';')[0]

    //simpan ke global variable
    GlobalVariable.session_cookie = cleanCookie
    
    println "SUKSES! Cookie tersimpan: " + cleanCookie
} else {
    KeywordUtil.markFailedAndStop("FATAL: Header Set-Cookie tidak ditemukan")
}