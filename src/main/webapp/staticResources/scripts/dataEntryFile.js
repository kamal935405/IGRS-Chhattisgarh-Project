var engWords;

var hindiConvert;



function retrieveView() {
	document.getElementById('id01').style.display = 'none';

	$
		.ajax({
			type: "GET",
			url: "deleteStaticResourcesFile",


			cache: false,

			success: function(response) {


				console.log(response);

			},
			error: function(error) {


				console.log(error);

			}

		});




}


function viewFile2(recordNo, sno, right) {

	document.getElementById('fileId').value = recordNo;
	document.getElementById('fileId1').value = recordNo;
	if (right == '1') {
		fileId = recordNo;
		var url = 'viewFile2?department=DataEntry&fileId=' + recordNo + '&sno=' + sno;
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		document.getElementById('id01').style.display = 'block';
		document.getElementById('div').innerHTML = '<p style="margin-top: 20%; font-size: 22px;  text-align: center;">Opening File...</p>';
		try {
			request.onreadystatechange = setFile;
			request.open("GET", url, true);
			request.send();
		}
		catch (e) { }
	}
	else
		setContent('You are not authorized to viewing files.');
}


var fileId, currentNote, currentCorr, noteCount, corrCount, page;

function setFile() {
	if (request.readyState == 4) {
		var data = request.responseText.split('<@>');
		fileId = data[0];
		noteCount = data[1];
		var notePage = document.getElementById('notePage');
		notePage.value = noteCount;
		getPage('div', 1);

	}

}


function nexPre(type, opr) {
	if (type == 'div') {
		if (opr == 'pre' && currentNote != 1)
			currentNote = currentNote - 1;
		if (opr == 'nex' && currentNote < (noteCount - 1))
			currentNote = currentNote + 1;
		getPage(type, currentNote);
	}
	setPageList();
}
function getPage(type, page) {
	var div = document.getElementById(type);
	if (page == 'self') {
		page = parseInt(document.getElementById('notePage').value);
		if (type == 'notePage')
			div = document.getElementById('noteDiv');

	}
	if (type == 'noteDiv' || type == 'div') {
		currentNote = page;
		div.innerHTML = '<object oncontextmenu="return false" style="height: 100%; width: 100%;" data="staticResources/pdfs/'
			+ fileId + '.pdf#toolbar=0"></object>';
	}
}
function setPageList() {
	var notePage = document.getElementById('notePage');
	for (var i = 0; i < noteCount; i++) {
		if (i == 0) {
			notePage.innerHTML = '<option value="Select">Select</option>';
		} else {
			notePage.innerHTML = notePage.innerHTML
				+ '<option value="' + i + '">' + i + '</option>'
		}
	}

}




function
	fire_ajax_submit() {

	document.getElementById('submitButton').style.display = 'none';
	var fileId = document.getElementById('fileId').value;

	var fileId1 = document.getElementById('fileId1').value;

	var district = document.getElementById('district').value;

	var subDistrict = document.getElementById('subDistrict').value;

	var volumeNo = document.getElementById('volumeNo').value;

	var bookNo = document.getElementById('bookNo').value;

	var documentNo = document.getElementById('documentNo').value;

	var pageFrom = document.getElementById('pageFrom').value;

	var pageTo = document.getElementById('pageTo').value;

	var dateOfRegistration = document.getElementById('dateOfRegistration').value;

	var documentType = document.getElementById('documentType').value;

	var registrationDistrict = document.getElementById('registrationDistrict').value;

	var srLocation = document.getElementById('srLocation').value;

	var revenueDistrict = document.getElementById('revenueDistrict').value;

	var marketValue = document.getElementById('marketValue').value;

	var saleValue = document.getElementById('saleValue').value;

	var stampDuty = document.getElementById('stampDuty').value;

	var registrationFee = document.getElementById('registrationFee').value;

	var tehsil = document.getElementById('tehsil').value;

	var areaType = document.getElementById('areaType').value;
	var wardName = document.getElementById('wardName').value;
	var wardNameHindi = document.getElementById('wardNameHindi').value;

	var villageName = document.getElementById('villageName').value;

	var villageNameHindi = document.getElementById('villageNameHindi').value;

	var areaName = document.getElementById('areaName').value;

	var houseNo = document.getElementById('houseNo').value;

	var halkaNo = document.getElementById('halkaNo').value;

	var villageCode = document.getElementById('villageCode').value;

	var khasraNo = document.getElementById('khasraNo').value;

	var area = document.getElementById('area').value;

	var areaUnit = document.getElementById('areaUnit').value;

	var partyType1 = document.getElementById('partyType1').value;

	var partyName1 = document.getElementById('partyName1').value;

	var partyName1Hindi = document.getElementById('partyName1Hindi').value;

	var relativeType1 = document.getElementById('relativeType1').value;

	var relativeName1 = document.getElementById('relativeName1').value;

	var relativeName1Hindi = document.getElementById('relativeName1Hindi').value;

	var panNo1 = document.getElementById('panNo1').value;

	var sex1 = document.getElementById('sex1').value;

	var caste1 = document.getElementById('caste1').value;

	var address1 = document.getElementById('address1').value;

	var address1Hindi = "न";

	var partyType2 = document.getElementById('partyType2').value;

	var partyName2 = document.getElementById('partyName2').value;

	var partyName2Hindi = document.getElementById('partyName2Hindi').value;

	var relativeType2 = document.getElementById('relativeType2').value;

	var relativeName2 = document.getElementById('relativeName2').value;

	var relativeName2Hindi = document.getElementById('relativeName2Hindi').value;

	var panNo2 = document.getElementById('panNo2').value;

	var sex2 = document.getElementById('sex2').value;

	var caste2 = document.getElementById('caste2').value;

	var address2 = document.getElementById('address2').value;

	var address2Hindi = "न";

	var dateOfReg = document.getElementById('dateOfRegistration').value;


	const startDate = new Date('1983-01-01');
	const endDate = new Date('2018-12-31');





	if (fileId == '') {
		setContent1("Kindly Fill FileId"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (district == '') {
		setContent1("Kindly Fill District"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (subDistrict == 'Select') {
		setContent1("Kindly Fill Sub District"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (volumeNo == '') {
		setContent1("Kindly Fill Volume No"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (bookNo == '') {
		setContent1("Kindly Fill Book No"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (documentNo == '') {
		setContent1("Kindly Fill Document No"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (pageFrom == '') {
		setContent1("Kindly Fill Page From"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (pageTo == '') {
		setContent1("Kindly Fill Page To"); document.getElementById('submitButton').style.display = 'block';
	}
	else if (dateOfRegistration == '') {
		setContent1("Kindly Fill Date Of Registration"); document.getElementById('submitButton').style.display = 'block';
	}
	else
		if (new Date(dateOfRegistration) < startDate || new Date(dateOfRegistration) > endDate) {
			setContent1("The Date of registration must be between 01-01-1983 to 31-12-2018");
			document.getElementById("dateOfRegistration").value = "";
			document.getElementById('submitButton').style.display = 'block';
			return false;
		}
		else if (documentType == '') {
			setContent1("Kindly Fill Document Type"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (registrationDistrict == '') {
			setContent1("Kindly Fill Registration District"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (srLocation == '') {
			setContent1("Kindly Fill Sr Location"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (revenueDistrict == '') {
			setContent1("Kindly Fill Revenue District"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (marketValue == '') {
			setContent1("Kindly Fill Market Value"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (saleValue == '') {
			setContent1("Kindly Fill Sale Value"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (stampDuty == '') {
			setContent1("Kindly Fill Stamp Duty"); document.getElementById('submitButton').style.display = 'block';
		} else if (registrationFee == '') {
			setContent1("Kindly Fill Registration Fee"); document.getElementById('submitButton').style.display = 'block';
		} else if (tehsil == '') {
			setContent1("kindly fill Tehsil"); document.getElementById('submitButton').style.display = 'block';
		} else if (areaType == '') {
			setContent1("Kindly Fill Area Type"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (wardName == '') {
			setContent1("Kindly Fill Ward Name"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (wardNameHindi == '') {
			setContent1("Kindly Fill Ward Name Hindi"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (villageName == '') {
			setContent1("Kindly Fill Village Name"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (villageNameHindi == '') {
			setContent1("Kindly Fill VillageNameHindi"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (areaName == '') {
			setContent1("Kindly Fill AreaName"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (houseNo == '') {
			setContent1("Kindly Fill HouseNo"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (halkaNo == '') {
			setContent1("Kindly Fill HalkaNo"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (villageCode == '') {
			setContent1("Kindly Fill VillageCode"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (khasraNo == '') {
			setContent1("Kindly Fill Khasra No"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (area == '') {
			setContent1("Kindly Fill Area"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (areaUnit == '') {
			setContent1("Kindly Fill Area Unit"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (partyType1 == '') {
			setContent1("Kindly Fill Party Type 1"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (partyName1 == '') {
			setContent1("Kindly Fill Party Name 1 "); document.getElementById('submitButton').style.display = 'block';
		}
		else if (partyName1Hindi == '') {
			setContent1("Kindly Fill Party Name 1 Hindi "); document.getElementById('submitButton').style.display = 'block';
		}
		else if (relativeType1 == '') {
			setContent1("Kindly Fill Relative Type 1"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (relativeName1 == '') {
			setContent1("Kindly Fill Relative Name 1"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (relativeName1Hindi == '') {
			setContent1("Kindly Fill Relative Name1 Hindi"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (panNo1 == '') {
			setContent1("Kindly Fill Pan No 1 "); document.getElementById('submitButton').style.display = 'block';
		} else if (sex1 == '') {
			setContent1("Kindly Fill Sex 1"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (caste1 == '') {
			setContent1("Kindly Fill Caste 1"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (address1 == '') {
			setContent1("Kindly Fill all Address 1"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (address1Hindi == '') {
			setContent1("Kindly Fill Address 1 Hindi"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (partyType2 == '') {
			setContent1("Kindly Fill Party Type 2"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (partyName2 == '') {
			setContent1("Kindly Fill Party Name 2"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (partyName2Hindi == '') {
			setContent1("Kindly Fill Party Name 2 Hindi"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (relativeType2 == '') {
			setContent1("Kindly Fill Relative Type 2"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (relativeName2 == '') {
			setContent1("Kindly Fill Relative Name 2"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (relativeName2Hindi == '') {
			setContent1("Kindly Fill Relative Name 2 Hindi"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (panNo2 == '') {
			setContent1("Kindly Fill Pan No 2"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (sex2 == '') {
			setContent1("Kindly Fill Sex 2"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (caste2 == '') {
			setContent1("Kindly Fill Caste 2"); document.getElementById('submitButton').style.display = 'block';
		}
		else if (address2 == '') {
			setContent1("Kindly Fill Address 2");
			document.getElementById('submitButton').style.display = 'block';
		}
		else if (address2Hindi == '') {

			setContent1("Kindly Fill Address 2 Hindi"); document.getElementById('submitButton').style.display = 'block';

		}
		/* else if(fields1!=0 ){
		  
		  alert("field1 is not zero");
	  } */

		else {

			var form = $('#up1Form')[0];

			var data = new FormData(form);

			$.ajax({
				type: "POST",

				url: "uploadDataForm",
				data: data,
				//http://api.jquery.com/jQuery.ajax/
				//https://developer.mozilla.org/en-US/docs/Web/API/FormData/Using_FormData_Objects
				processData: false, //prevent jQuery from automatically transforming the data into a query string
				contentType: false,
				cache: false,
				timeout: 600000,
				success: function(response) {
					document.getElementById('submitButton').style.display = 'block';
					console.log(response);

					if (response == 'pdfMismatch') {
						setContent1('Pdf or FileId does not exist');

					}
					else if (response == 'fileId') {
						setContent1('fileId is mandatory');

					}
					else if (response == 'volumeNo') {
						setContent1('No Entry for VolumeNo. in Register Form');
					}
					else if (response == 'volDoc') {
						setContent1('volumeNo and DocumentNo mismatch with fileId');
					}


					else if (response == 'noVolume') {
						setContent1('No Entry for VolumeNo.');
					}
					else if (response == 'duplicate') {
						setContent1('Duplicate Entry');
					}
					else if (response == 'Success') {
						setContent1('Record is uploaded successfully');
						closeUpdateForm2();
						location.reload();
					}
					else if (response == 'HindiConEng') {
						setContent1('Your Hindi Data contains English Character!');
					}
					else if (response == 'unMatch') {
						setContent1('Your fileId contain some wrong code!');
					}

					else {
						setContent1('Something went wrong');
					}

					


				},
				error: function(e) {
					document.getElementById('submitButton').style.display = 'block';
					$("#result").text(e.responseText);
					closeUpdateForm2();
					console.log("ERROR : ", e);

				}
			});

		}
}

function closeUpdateForm2() {
	document.getElementById('id01').style.display = 'none';



	try {

		var fileId = document.getElementById('fileId').value;

		$.ajax({
			type: "GET",
			url: "closeUpdateForm2",
			data: {
				"fileId": fileId,
				"count": noteCount,
			},
			success: function(response) {
				document.getElementById('id01').style.display = 'none';

			},
			error: function(error) {
				console.log(error);

			}

		});

	} catch (e) {
	}

}



function downloadFile(sno, accountNo, right) {
	if (right == '1')
		window.location = "downloadFile?department=OCR&fileId=" + fileId + "&sno=" + sno;
	else
		setContent('You are not authorised to download file!');
}
function generateReport(report) {
	if (report == '1')
		document.getElementById('reportForm').submit();
	else
		setContent('You are authorized to generate report!');
}
function updateFile(sno, right) {
	if (right == '1')
		window.location = 'updateFile?department=OCR&sno=' + sno;
	else
		setContent('You are not authorised to update Files.');
}
function trackFile(recordNo) {
	window.open("trackRecord?department=OCR&accountNo=" + recordNo, "", "width=1200,height=700");
}
function setContent(content) {
	document.getElementById('jsMsg').innerHTML = content;
	document.getElementById('jsModal').style.display = 'block';
}

function setContent1(content) {
	document.getElementById('jsMsg1').innerHTML = content;
	document.getElementById('jsModal1').style.display = 'block';
}

function selectSubDistrictDropdown() {
	document.getElementById('srLocations').innerHTML = '';
	document.getElementById('srLocation').value = '';
	document.getElementById('registrationDistricts').innerHTML = '';
	document.getElementById('registrationDistrict').value = '';
	document.getElementById('revenueDistricts').innerHTML = '';
	document.getElementById('revenueDistrict').value = '';
	
	var district = document.getElementById('district');
	
if(district.value=='BalodaBazar'){
var url = "staticResources/json/BalodaBazar.json";
}else if(district.value=='Balod'){
var url = "staticResources/json/Balod.json";
}
else if(district.value=='Bastar'){
var url = "staticResources/json/Bastar.json";
}
else if(district.value=='Bemetara'){
var url = "staticResources/json/Bemetara.json";
}
else if(district.value=='Bilaspur'){
var url = "staticResources/json/Bilaspur.json";
}
else if(district.value=='Dantewada'){
var url = "staticResources/json/Dantewada.json";
}
else if(district.value=='Dhamtari'){
var url = "staticResources/json/Dhamtari.json";
}
else if(district.value=='Durg'){
var url = "staticResources/json/Durg.json";
}
else if(district.value=='Gariyaband'){
var url = "staticResources/json/Gariyaband.json";
}
else if(district.value=='JanjgirChampa'){
var url = "staticResources/json/JanjgirChampa.json";
}
else if(district.value=='Jashpur'){
var url = "staticResources/json/Jashpur.json";
}
else if(district.value=='Kanker'){
var url = "staticResources/json/Kanker.json";
}
else if(district.value=='Korba'){
var url = "staticResources/json/Korba.json";
}
else if(district.value=='Koriya'){
var url = "staticResources/json/Koriya.json";
}
else if(district.value=='Mahasamund'){
var url = "staticResources/json/Mahasamund.json";
}
else if(district.value=='Mungeli'){
var url = "staticResources/json/Mungeli.json";
}
else if(district.value=='Raigarh'){
var url = "staticResources/json/Raigarh.json";
}
else if(district.value=='Raipur'){
var url = "staticResources/json/Raipur.json";
}
else if(district.value=='Rajnandgaon'){
var url = "staticResources/json/Rajnandgaon.json";
}
else if(district.value=='Kawardha'){
var url = "staticResources/json/Kawardha.json";
}else if(district.value=='Sarguja'){
var url = "staticResources/json/Sarguja.json";
}



	var xmlhttp = new XMLHttpRequest();
	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {
       var text1 = document.getElementById('vName');
	   var myArr = JSON.parse(xmlhttp.responseText);
	   var flag = "false";
	   myArr.forEach(function(item)  {
      var option = document.createElement('option');
      var  a= Object.keys(myArr[0]);
     var options = '';
for (var i = 0; i < a.length; i++) {
  options += '<option value="' + a[i] + '" />';
}

document.getElementById('vName').innerHTML = options;
       
        text1.appendChild(option);
         });
		
		}
	};
	
	xmlhttp.open("GET", url, true);
	xmlhttp.send();
	

	var url = "getHelp?help=getSubDistrict&key=subDistrict&value=";
	for (var i = 0; i < district.length; i++) {
		if (district.options[i].selected) {
			url = url + district.options[i].value + ",";
		}
	}

	document.getElementById('srLocation').value = document.getElementById('district').value;
	document.getElementById('registrationDistrict').value = document.getElementById('district').value;
	document.getElementById('revenueDistrict').value = document.getElementById('district').value;


	if (window.XMLHttpRequest)
		request = new XMLHttpRequest();
	else if (window.ActiveXObject)
		request = new ActiveXObject("Microsoft.XMLHTTP");
	try {
		request.onreadystatechange = setSubDistrict;
		request.open("GET", url, true);
		request.send();
	}
	catch (e) {
		alert(e);
	}



	//update by ankush 
	//add Data List into partyName on select district
	var partyNameJsonURL = "staticResources/json/partyName.json";
	var xmlhttp1 = new XMLHttpRequest();
	xmlhttp1.onreadystatechange = function() {
		if (xmlhttp1.readyState == 4 && xmlhttp1.status == 200) {
			var partyNameJsonData = JSON.parse(xmlhttp1.responseText);

			partyNameJsonData.forEach(function(item) {
				var a = Object.keys(partyNameJsonData[0]);
				var options = '';
				for (var i = 0; i < a.length; i++) {
					options += '<option value="' + a[i] + '" />';
				}

				document.getElementById('partyNameJSONList').innerHTML = options;
			});
		}

	}
	xmlhttp1.open("GET", partyNameJsonURL, true);
	xmlhttp1.send();
	
	
	

	//for ward name datalist of subDistrict 
	var xmlhttp3 = new XMLHttpRequest();
	xmlhttp3.onreadystatechange = function() {
		if (xmlhttp3.readyState == 4 && xmlhttp3.status == 200) {
			var text1 = document.getElementById('wardName');
			var myArr = JSON.parse(xmlhttp3.responseText);
			myArr.forEach(function(item) {
				var option = document.createElement('option');
				var a = Object.keys(myArr[0]);
				var options = '';
				for (var i = 0; i < a.length; i++) {
					options += '<option value="' + a[i] + '" />';
				}

				document.getElementById('wardNameDatalist').innerHTML = options;
				text1.appendChild(option);
			});

		}
	};

	xmlhttp3.open("GET", "staticResources/json/wardName.json", true);
	xmlhttp3.send();
}

function setSubDistrict() {
	var subDistrictMenu = document.getElementById("subDistrict");
	var options;
	if (request.readyState == 4) {
		var val = request.responseText.split('<@>');
		for (var i = 0; i < val.length; i++)
			options = options + '<option value="' + val[i] + '">' + val[i] + "</option>";
		subDistrictMenu.innerHTML = options;


	}
}






const optionGlobal = {};
const engWord = [];

var option, text, hindi, list, listGlobal;


function onTypeEnglish(engWord) {


	engWords = engWord;
	text = document.getElementById(engWords).value;



	var text = document.getElementById(engWords).value;
	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt(response) {
	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	//var val=request.responseText;

	//var val=request.responseText;
	if (engWords == "villageName") {
		document.getElementById('villageNameHindi').value = val;
	}
	else if (engWords == "wardName") {
		document.getElementById('wardNameHindi').value = val;
	}
	else if (engWords == "partyName1") {
		document.getElementById('partyName1Hindi').value = val;
	}
	else if (engWords == "relativeName1") {
		document.getElementById('relativeName1Hindi').value = val;
	}
	else if (engWords == "address1") {
		document.getElementById('address1Hindi').value = val;
	}


	else if (engWords == "partyName11") {
		document.getElementById('partyName1Hindi1').value = val;
	}

	else if (engWords == "relativeName11") {
		document.getElementById('relativeName1Hindi1').value = val;
	}

	else if (engWords == "address11") {
		document.getElementById('address1Hindi1').value = val;
	}

	else if (engWords == "partyName12") {
		document.getElementById('partyName1Hindi2').value = val;
	}

	else if (engWords == "relativeName12") {
		document.getElementById('relativeName1Hindi2').value = val;
	}

	else if (engWords == "address12") {
		document.getElementById('address1Hindi2').value = val;
	}
	else if (engWords == "partyName13") {
		document.getElementById('partyName1Hindi3').value = val;
	}

	else if (engWords == "relativeName13") {
		document.getElementById('relativeName1Hindi3').value = val;
	}

	else if (engWords == "address13") {
		document.getElementById('address1Hindi3').value = val;
	}

	else if (engWords == "partyName14") {
		document.getElementById('partyName1Hindi4').value = val;
	}

	else if (engWords == "relativeName14") {
		document.getElementById('relativeName1Hindi4').value = val;
	}

	else if (engWords == "address14") {
		document.getElementById('address1Hindi4').value = val;
	}

	else if (engWords == "partyName15") {
		document.getElementById('partyName1Hindi5').value = val;
	}

	else if (engWords == "relativeName15") {
		document.getElementById('relativeName1Hindi5').value = val;
	}

	else if (engWords == "address15") {
		document.getElementById('address1Hindi5').value = val;
	}

	else if (engWords == "partyName16") {
		document.getElementById('partyName1Hindi6').value = val;
	}

	else if (engWords == "relativeName16") {
		document.getElementById('relativeName1Hindi6').value = val;
	}

	else if (engWords == "address16") {
		document.getElementById('address1Hindi6').value = val;
	}

	else if (engWords == "partyName17") {
		document.getElementById('partyName1Hindi7').value = val;
	}

	else if (engWords == "relativeName17") {
		document.getElementById('relativeName1Hindi7').value = val;
	}

	else if (engWords == "address17") {
		document.getElementById('address1Hindi7').value = val;
	}

	else if (engWords == "partyName18") {
		document.getElementById('partyName1Hindi8').value = val;
	}

	else if (engWords == "relativeName18") {
		document.getElementById('relativeName1Hindi8').value = val;
	}

	else if (engWords == "address18") {
		document.getElementById('address1Hindi8').value = val;
	}

	else if (engWords == "partyName19") {
		document.getElementById('partyName1Hindi9').value = val;
	}

	else if (engWords == "relativeName19") {
		document.getElementById('relativeName1Hindi9').value = val;
	}

	else if (engWords == "address19") {
		document.getElementById('address1Hindi9').value = val;
	}

	else if (engWords == "partyName110") {
		document.getElementById('partyName1Hindi10').value = val;
	}

	else if (engWords == "relativeName110") {
		document.getElementById('relativeName1Hindi10').value = val;
	}


	else if (engWords == "address110") {
		document.getElementById('address1Hindi10').value = val;
	}

	else if (engWords == "partyName111") {
		document.getElementById('partyName1Hindi11').value = val;
	}

	else if (engWords == "relativeName111") {
		document.getElementById('relativeName1Hindi11').value = val;
	}

	else if (engWords == "address111") {
		document.getElementById('address1Hindi11').value = val;
	}

	else if (engWords == "partyName112") {
		document.getElementById('partyName1Hindi12').value = val;
	}

	else if (engWords == "relativeName112") {
		document.getElementById('relativeName1Hindi12').value = val;
	}

	else if (engWords == "address112") {
		document.getElementById('address1Hindi12').value = val;
	}

	else if (engWords == "partyName113") {
		document.getElementById('partyName1Hindi13').value = val;
	}

	else if (engWords == "relativeName113") {
		document.getElementById('relativeName1Hindi13').value = val;
	}

	else if (engWords == "address113") {
		document.getElementById('address1Hindi13').value = val;
	}

	else if (engWords == "partyName114") {
		document.getElementById('partyName1Hindi14').value = val;
	}

	else if (engWords == "relativeName114") {
		document.getElementById('relativeName1Hindi14').value = val;
	}

	else if (engWords == "address114") {
		document.getElementById('address1Hindi14').value = val;
	}

	else if (engWords == "partyName115") {
		document.getElementById('partyName1Hindi15').value = val;
	}

	else if (engWords == "relativeName115") {
		document.getElementById('relativeName1Hindi15').value = val;
	}

	else if (engWords == "address115") {
		document.getElementById('address1Hindi15').value = val;
	}

	else if (engWords == "partyName116") {
		document.getElementById('partyName1Hindi16').value = val;
	}

	else if (engWords == "relativeName116") {
		document.getElementById('relativeName1Hindi16').value = val;
	}

	else if (engWords == "address116") {
		document.getElementById('address1Hindi16').value = val;
	}

	else if (engWords == "partyName117") {
		document.getElementById('partyName1Hindi17').value = val;
	}

	else if (engWords == "relativeName117") {
		document.getElementById('relativeName1Hindi17').value = val;
	}

	else if (engWords == "address117") {
		document.getElementById('address1Hindi17').value = val;
	}

	else if (engWords == "partyName118") {
		document.getElementById('partyName1Hindi18').value = val;
	}

	else if (engWords == "relativeName118") {
		document.getElementById('relativeName1Hindi18').value = val;
	}

	else if (engWords == "address118") {
		document.getElementById('address1Hindi18').value = val;
	}

	else if (engWords == "partyName119") {
		document.getElementById('partyName1Hindi19').value = val;
	}

	else if (engWords == "relativeName119") {
		document.getElementById('relativeName1Hindi19').value = val;
	}

	else if (engWords == "address119") {
		document.getElementById('address1Hindi19').value = val;
	}

	else if (engWords == "partyName120") {
		document.getElementById('partyName1Hindi20').value = val;
	}

	else if (engWords == "relativeName120") {
		document.getElementById('relativeName1Hindi20').value = val;
	}

	else if (engWords == "address120") {
		document.getElementById('address1Hindi20').value = val;
	}

	else if (engWords == "partyName121") {
		document.getElementById('partyName1Hindi21').value = val;
	}

	else if (engWords == "relativeName121") {
		document.getElementById('relativeName1Hindi21').value = val;
	}

	else if (engWords == "address121") {
		document.getElementById('address1Hindi21').value = val;
	}

	else if (engWords == "partyName122") {
		document.getElementById('partyName1Hindi22').value = val;
	}

	else if (engWords == "relativeName122") {
		document.getElementById('relativeName1Hindi22').value = val;
	}

	else if (engWords == "address122") {
		document.getElementById('address1Hindi22').value = val;
	}

	else if (engWords == "partyName123") {
		document.getElementById('partyName1Hindi23').value = val;
	}

	else if (engWords == "relativeName123") {
		document.getElementById('relativeName1Hindi23').value = val;
	}

	else if (engWords == "address123") {
		document.getElementById('address1Hindi23').value = val;
	}

	else if (engWords == "partyName124") {
		document.getElementById('partyName1Hindi24').value = val;
	}

	else if (engWords == "relativeName124") {
		document.getElementById('relativeName1Hindi24').value = val;
	}

	else if (engWords == "address124") {
		document.getElementById('address1Hindi24').value = val;
	}

	else if (engWords == "partyName2") {
		document.getElementById('partyName2Hindi').value = val;
	}
	else if (engWords == "relativeName2") {
		document.getElementById('relativeName2Hindi').value = val;
	}
	else if (engWords == "address2") {
		document.getElementById('address2Hindi').value = val;
	}


	else if (engWords == "partyName21") {
		document.getElementById('partyName2Hindi1').value = val;
	}

	else if (engWords == "relativeName21") {
		document.getElementById('relativeName2Hindi1').value = val;
	}

	else if (engWords == "address21") {
		document.getElementById('address2Hindi1').value = val;
	}

	else if (engWords == "partyName22") {
		document.getElementById('partyName2Hindi2').value = val;
	}

	else if (engWords == "relativeName22") {
		document.getElementById('relativeName2Hindi2').value = val;
	}

	else if (engWords == "address22") {
		document.getElementById('address2Hindi2').value = val;
	}
	else if (engWords == "partyName23") {
		document.getElementById('partyName2Hindi3').value = val;
	}

	else if (engWords == "relativeName23") {
		document.getElementById('relativeName2Hindi3').value = val;
	}

	else if (engWords == "address23") {
		document.getElementById('address2Hindi3').value = val;
	}

	else if (engWords == "partyName24") {
		document.getElementById('partyName2Hindi4').value = val;
	}

	else if (engWords == "relativeName24") {
		document.getElementById('relativeName2Hindi4').value = val;
	}

	else if (engWords == "address24") {
		document.getElementById('address2Hindi4').value = val;
	}

	else if (engWords == "partyName25") {
		document.getElementById('partyName2Hindi5').value = val;
	}

	else if (engWords == "relativeName25") {
		document.getElementById('relativeName2Hindi5').value = val;
	}

	else if (engWords == "address25") {
		document.getElementById('address2Hindi5').value = val;
	}

	else if (engWords == "partyName26") {
		document.getElementById('partyName2Hindi6').value = val;
	}

	else if (engWords == "relativeName26") {
		document.getElementById('relativeName2Hindi6').value = val;
	}

	else if (engWords == "address26") {
		document.getElementById('address2Hindi6').value = val;
	}

	else if (engWords == "partyName27") {
		document.getElementById('partyName2Hindi7').value = val;
	}

	else if (engWords == "relativeName27") {
		document.getElementById('relativeName2Hindi7').value = val;
	}

	else if (engWords == "address27") {
		document.getElementById('address2Hindi7').value = val;
	}

	else if (engWords == "partyName28") {
		document.getElementById('partyName2Hindi8').value = val;
	}

	else if (engWords == "relativeName28") {
		document.getElementById('relativeName2Hindi8').value = val;
	}

	else if (engWords == "address28") {
		document.getElementById('address2Hindi8').value = val;
	}

	else if (engWords == "partyName29") {
		document.getElementById('partyName2Hindi9').value = val;
	}

	else if (engWords == "relativeName29") {
		document.getElementById('relativeName2Hindi9').value = val;
	}

	else if (engWords == "address29") {
		document.getElementById('address2Hindi9').value = val;
	}

	else if (engWords == "partyName210") {
		document.getElementById('partyName2Hindi10').value = val;
	}

	else if (engWords == "relativeName210") {
		document.getElementById('relativeName2Hindi10').value = val;
	}

	else if (engWords == "address210") {
		document.getElementById('address2Hindi10').value = val;
	}

	else if (engWords == "partyName211") {
		document.getElementById('partyName2Hindi11').value = val;
	}

	else if (engWords == "relativeName211") {
		document.getElementById('relativeName2Hindi11').value = val;
	}

	else if (engWords == "address211") {
		document.getElementById('address2Hindi11').value = val;
	}

	else if (engWords == "partyName212") {
		document.getElementById('partyName2Hindi12').value = val;
	}

	else if (engWords == "relativeName212") {
		document.getElementById('relativeName2Hindi12').value = val;
	}

	else if (engWords == "address212") {
		document.getElementById('address2Hindi12').value = val;
	}

	else if (engWords == "partyName213") {
		document.getElementById('partyName2Hindi13').value = val;
	}

	else if (engWords == "relativeName213") {
		document.getElementById('relativeName2Hindi13').value = val;
	}

	else if (engWords == "address213") {
		document.getElementById('address2Hindi13').value = val;
	}

	else if (engWords == "partyName214") {
		document.getElementById('partyName2Hindi14').value = val;
	}

	else if (engWords == "relativeName214") {
		document.getElementById('relativeName2Hindi14').value = val;
	}

	else if (engWords == "address214") {
		document.getElementById('address2Hindi14').value = val;
	}

	else if (engWords == "partyName215") {
		document.getElementById('partyName2Hindi15').value = val;
	}

	else if (engWords == "relativeName215") {
		document.getElementById('relativeName2Hindi15').value = val;
	}

	else if (engWords == "address215") {
		document.getElementById('address2Hindi15').value = val;
	}

	else if (engWords == "partyName216") {
		document.getElementById('partyName2Hindi16').value = val;
	}

	else if (engWords == "relativeName216") {
		document.getElementById('relativeName2Hindi16').value = val;
	}

	else if (engWords == "address216") {
		document.getElementById('address2Hindi16').value = val;
	}

	else if (engWords == "partyName217") {
		document.getElementById('partyName2Hindi17').value = val;
	}

	else if (engWords == "relativeName217") {
		document.getElementById('relativeName2Hindi17').value = val;
	}

	else if (engWords == "address217") {
		document.getElementById('address2Hindi17').value = val;
	}

	else if (engWords == "partyName218") {
		document.getElementById('partyName2Hindi18').value = val;
	}

	else if (engWords == "relativeName218") {
		document.getElementById('relativeName2Hindi18').value = val;
	}

	else if (engWords == "address218") {
		document.getElementById('address2Hindi18').value = val;
	}

	else if (engWords == "partyName219") {
		document.getElementById('partyName2Hindi19').value = val;
	}

	else if (engWords == "relativeName219") {
		document.getElementById('relativeName2Hindi19').value = val;
	}

	else if (engWords == "address219") {
		document.getElementById('address2Hindi19').value = val;
	}

	else if (engWords == "partyName220") {
		document.getElementById('partyName2Hindi20').value = val;
	}

	else if (engWords == "relativeName220") {
		document.getElementById('relativeName2Hindi20').value = val;
	}

	else if (engWords == "address220") {
		document.getElementById('address2Hindi20').value = val;
	}

	else if (engWords == "partyName221") {
		document.getElementById('partyName2Hindi21').value = val;
	}

	else if (engWords == "relativeName221") {
		document.getElementById('relativeName2Hindi21').value = val;
	}

	else if (engWords == "address221") {
		document.getElementById('address2Hindi21').value = val;
	}

	else if (engWords == "partyName222") {
		document.getElementById('partyName2Hindi22').value = val;
	}

	else if (engWords == "relativeName222") {
		document.getElementById('relativeName2Hindi22').value = val;
	}

	else if (engWords == "address222") {
		document.getElementById('address2Hindi22').value = val;
	}

	else if (engWords == "partyName223") {
		document.getElementById('partyName2Hindi23').value = val;
	}

	else if (engWords == "relativeName223") {
		document.getElementById('relativeName2Hindi23').value = val;
	}

	else if (engWords == "address223") {
		document.getElementById('address2Hindi23').value = val;
	}

	else if (engWords == "partyName224") {
		document.getElementById('partyName2Hindi24').value = val;
	}

	else if (engWords == "relativeName224") {
		document.getElementById('relativeName2Hindi24').value = val;
	}

	else if (engWords == "address224") {
		document.getElementById('address2Hindi24').value = val;
	}



}








function addInput() {
	/*  document.getElementById('text').innerHTML += "<input ='villageName' name='villageName"+fields+"' /><br />"; */
	if (fields == 0) {
		document.getElementById('party1id1').style.display = "block";
		++fields;
	}
	else if (fields == 1) {
		document.getElementById('party1id2').style.display = "block";
		++fields;
	}
	else if (fields == 2) {
		document.getElementById('party1id3').style.display = "block";
		++fields;
	}
	else if (fields == 3) {
		document.getElementById('party1id4').style.display = "block";
		++fields;
	}
	else if (fields == 4) {
		document.getElementById('party1id5').style.display = "block";
		++fields;
	}
	else if (fields == 5) {
		document.getElementById('party1id6').style.display = "block";
		++fields;
	}
	else if (fields == 6) {
		document.getElementById('party1id7').style.display = "block";
		++fields;
	}
	else if (fields == 7) {
		document.getElementById('party1id8').style.display = "block";
		++fields;
	}
	else if (fields == 8) {
		document.getElementById('party1id9').style.display = "block";
		++fields;
	}
	else if (fields == 9) {
		document.getElementById('party1id10').style.display = "block";
		++fields;
	}
	else if (fields == 10) {
		document.getElementById('party1id11').style.display = "block";
		++fields;
	}
	else if (fields == 11) {
		document.getElementById('party1id12').style.display = "block";
		++fields;
	}
	else if (fields == 12) {
		document.getElementById('party1id13').style.display = "block";
		++fields;
	}
	else if (fields == 13) {
		document.getElementById('party1id14').style.display = "block";
		++fields;
	}
	else if (fields == 14) {
		document.getElementById('party1id15').style.display = "block";
		++fields;
	}
	else if (fields == 15) {
		document.getElementById('party1id16').style.display = "block";
		++fields;
	}
	else if (fields == 16) {
		document.getElementById('party1id17').style.display = "block";
		++fields;
	}
	else if (fields == 17) {
		document.getElementById('party1id18').style.display = "block";
		++fields;
	}
	else if (fields == 18) {
		document.getElementById('party1id19').style.display = "block";
		++fields;
	}
	else if (fields == 19) {
		document.getElementById('party1id20').style.display = "block";
		++fields;
	}
	else if (fields == 20) {
		document.getElementById('party1id21').style.display = "block";
		++fields;
	}
	else if (fields == 21) {
		document.getElementById('party1id22').style.display = "block";
		++fields;
	}
	else if (fields == 22) {
		document.getElementById('party1id23').style.display = "block";
		++fields;
	}
	else if (fields == 23) {
		document.getElementById('party1id24').style.display = "block";
		++fields;
	}

	else {
		setContent1("Maximum 25 allowed");
	}




}

function addInput1() {
	/*  document.getElementById('text').innerHTML += "<input ='villageName' name='villageName"+fields+"' /><br />"; */
	if (fields1 == 0) {
		document.getElementById('party2id1').style.display = "block";
		++fields1;
	}
	else if (fields1 == 1) {
		document.getElementById('party2id2').style.display = "block";
		++fields1;
	}
	else if (fields1 == 2) {
		document.getElementById('party2id3').style.display = "block";
		++fields1;
	}
	else if (fields1 == 3) {
		document.getElementById('party2id4').style.display = "block";
		++fields1;
	}
	else if (fields1 == 4) {
		document.getElementById('party2id5').style.display = "block";
		++fields1;
	}
	else if (fields1 == 5) {
		document.getElementById('party2id6').style.display = "block";
		++fields1;
	}
	else if (fields1 == 6) {
		document.getElementById('party2id7').style.display = "block";
		++fields1;
	}
	else if (fields1 == 7) {
		document.getElementById('party2id8').style.display = "block";
		++fields1;
	}
	else if (fields1 == 8) {
		document.getElementById('party2id9').style.display = "block";
		++fields1;
	}
	else if (fields1 == 9) {
		document.getElementById('party2id10').style.display = "block";
		++fields1;
	}
	else if (fields1 == 10) {
		document.getElementById('party2id11').style.display = "block";
		++fields1;
	}
	else if (fields1 == 11) {
		document.getElementById('party2id12').style.display = "block";
		++fields1;
	}
	else if (fields1 == 12) {
		document.getElementById('party2id13').style.display = "block";
		++fields1;
	}
	else if (fields1 == 13) {
		document.getElementById('party2id14').style.display = "block";
		++fields1;
	}
	else if (fields1 == 14) {
		document.getElementById('party2id15').style.display = "block";
		++fields1;
	}
	else if (fields1 == 15) {
		document.getElementById('party2id16').style.display = "block";
		++fields1;
	}
	else if (fields1 == 16) {
		document.getElementById('party2id17').style.display = "block";
		++fields1;
	}
	else if (fields1 == 17) {
		document.getElementById('party2id18').style.display = "block";
		++fields1;
	}
	else if (fields1 == 18) {
		document.getElementById('party2id19').style.display = "block";
		++fields1;
	}

	else if (fields1 == 19) {
		document.getElementById('party2id20').style.display = "block";
		++fields1;
	}
	else if (fields1 == 20) {
		document.getElementById('party2id21').style.display = "block";
		++fields1;
	}
	else if (fields1 == 21) {
		document.getElementById('party2id22').style.display = "block";
		++fields1;
	}
	else if (fields1 == 22) {
		document.getElementById('party2id23').style.display = "block";
		++fields1;
	}
	else if (fields1 == 23) {
		document.getElementById('party2id24').style.display = "block";
		++fields1;
	}
	else {
		setContent1("Maximum 25 allowed");
	}


}





function fillAddressAbove() {
	var filladdress = document.getElementById("filladdress");
	var filladdress1 = document.getElementById("filladdress1");
	var filladdress2 = document.getElementById("filladdress2");
	var filladdress3 = document.getElementById("filladdress3");
	var filladdress4 = document.getElementById("filladdress4");
	var filladdress5 = document.getElementById("filladdress5");
	var filladdress6 = document.getElementById("filladdress6");
	var filladdress7 = document.getElementById("filladdress7");
	var filladdress8 = document.getElementById("filladdress8");
	var filladdress9 = document.getElementById("filladdress9");
	var filladdress10 = document.getElementById("filladdress10");
	var filladdress11 = document.getElementById("filladdress11");
	var filladdress12 = document.getElementById("filladdress12");
	var filladdress13 = document.getElementById("filladdress13");
	var filladdress14 = document.getElementById("filladdress14");
	var filladdress15 = document.getElementById("filladdress15");
	var filladdress16 = document.getElementById("filladdress16");
	var filladdress17 = document.getElementById("filladdress17");
	var filladdress18 = document.getElementById("filladdress18");
	var filladdress19 = document.getElementById("filladdress19");
	var filladdress20 = document.getElementById("filladdress20");
	var filladdress21 = document.getElementById("filladdress21");
	var filladdress22 = document.getElementById("filladdress22");
	var filladdress23 = document.getElementById("filladdress23");
	if (filladdress.checked == true) {

		var copyAddress1 = document.getElementById("address1").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address11").value = address1;
		document.getElementById("address1Hindi1").value = address2;

	}
	/* else if (filladdress.checked == false)
	 {
	 	
		 document.getElementById("address11").value = '';
		 document.getElementById("address1Hindi1").value = '';
	    
	 }*/

	if (filladdress1.checked == true) {

		var copyAddress1 = document.getElementById("address11").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi1").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address12").value = address1;
		document.getElementById("address1Hindi2").value = address2;
	}
	/* else if (filladdress1.checked == false)
	 {
	 	
		 document.getElementById("address12").value = '';
		 document.getElementById("address1Hindi2").value = '';
	    
	 }*/

	if (filladdress2.checked == true) {

		var copyAddress1 = document.getElementById("address12").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi2").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address13").value = address1;
		document.getElementById("address1Hindi3").value = address2;
	}
	/*  else if (filladdress2.checked == false)
	  {
	  	
		  document.getElementById("address13").value = '';
		  document.getElementById("address1Hindi3").value = '';
		 
	  }
	  */
	if (filladdress3.checked == true) {

		var copyAddress1 = document.getElementById("address13").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi3").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address14").value = address1;
		document.getElementById("address1Hindi4").value = address2;
	}
	/*   else if (filladdress3.checked == false)
	   {
	   	
		   document.getElementById("address14").value = '';
		   document.getElementById("address1Hindi4").value = '';
		  
	   }*/

	if (filladdress4.checked == true) {

		var copyAddress1 = document.getElementById("address14").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi4").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address15").value = address1;
		document.getElementById("address1Hindi5").value = address2;
	}
	/*else if (filladdress4.checked == false)
	{
		
		document.getElementById("address15").value = '';
		document.getElementById("address1Hindi5").value = '';
	   
	}*/

	if (filladdress5.checked == true) {

		var copyAddress1 = document.getElementById("address15").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi5").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;


		document.getElementById("address16").value = address1;
		document.getElementById("address1Hindi6").value = address2;

	}
	/*  else if (filladdress5.checked == false)
	  {
	 
		  document.getElementById("address16").value = '';
		  document.getElementById("address1Hindi6").value = '';
		 
	  }*/

	if (filladdress6.checked == true) {

		var copyAddress1 = document.getElementById("address16").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi6").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;


		document.getElementById("address17").value = address1;
		document.getElementById("address1Hindi7").value = address2;
	}
	/*  else if (filladdress6.checked == false)
	  {
	  	
		  document.getElementById("address17").value = '';
		  document.getElementById("address1Hindi7").value = '';
		 
	  }*/

	if (filladdress7.checked == true) {

		var copyAddress1 = document.getElementById("address17").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi7").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;


		document.getElementById("address18").value = address1;
		document.getElementById("address1Hindi8").value = address2;
	}
	/*   else if (filladdress7.checked == false)
	   {
	   	
		   document.getElementById("address18").value = '';
		   document.getElementById("address1Hindi8").value = '';
		  
	   }*/

	if (filladdress8.checked == true) {

		var copyAddress1 = document.getElementById("address18").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi8").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address19").value = address1;
		document.getElementById("address1Hindi9").value = address2;
	}
	/*   else if (filladdress8.checked == false)
	   {
	   	
		   document.getElementById("address19").value = '';
		   document.getElementById("address1Hindi9").value = '';
		  
	   }*/

	if (filladdress9.checked == true) {

		var copyAddress1 = document.getElementById("address19").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi9").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address110").value = address1;
		document.getElementById("address1Hindi10").value = address2;
	}
	/*  else if (filladdress9.checked == false)
	  {
	  	
		  document.getElementById("address110").value = '';
		  document.getElementById("address1Hindi10").value = '';
		 
	  }*/

	if (filladdress10.checked == true) {

		var copyAddress1 = document.getElementById("address110").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi10").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address111").value = address1;
		document.getElementById("address1Hindi11").value = address2;
	}
	/*    else if (filladdress10.checked == false)
		{
	    
			document.getElementById("address111").value = '';
			document.getElementById("address1Hindi11").value = '';
		   
		}*/

	if (filladdress11.checked == true) {

		var copyAddress1 = document.getElementById("address111").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi11").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address112").value = address1;
		document.getElementById("address1Hindi12").value = address2;
	}
	/*  else if (filladdress11.checked == false)
	  {
	  
		  document.getElementById("address112").value = '';
		  document.getElementById("address1Hindi12").value = '';
		 
	  }*/

	if (filladdress12.checked == true) {

		var copyAddress1 = document.getElementById("address112").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi12").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address113").value = address1;
		document.getElementById("address1Hindi13").value = address2;
	}
	/* else if (filladdress12.checked == false)
	 {
	 	
		 document.getElementById("address113").value = '';
		 document.getElementById("address1Hindi13").value = '';
	    
	 }*/

	if (filladdress13.checked == true) {

		var copyAddress1 = document.getElementById("address113").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi13").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address114").value = address1;
		document.getElementById("address1Hindi14").value = address2;
	}
	/*  else if (filladdress13.checked == false)
	  {
	  	
		  document.getElementById("address114").value = '';
		  document.getElementById("address1Hindi14").value = '';
		 
	  }*/

	if (filladdress14.checked == true) {

		var copyAddress1 = document.getElementById("address114").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi14").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address115").value = address1;
		document.getElementById("address1Hindi15").value = address2;
	}
	/*  else if (filladdress14.checked == false)
	  {
	  	
		  document.getElementById("address115").value = '';
		  document.getElementById("address1Hindi15").value = '';
		 
	  }*/

	if (filladdress15.checked == true) {

		var copyAddress1 = document.getElementById("address115").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi15").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address116").value = address1;
		document.getElementById("address1Hindi16").value = address2;
	}
	/*   else if (filladdress15.checked == false)
	   {
	   	
		   document.getElementById("address116").value = '';
		   document.getElementById("address1Hindi16").value = '';
		  
	   }*/

	if (filladdress16.checked == true) {

		var copyAddress1 = document.getElementById("address116").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi16").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address117").value = address1;
		document.getElementById("address1Hindi17").value = address2;
	}
	/* else if (filladdress16.checked == false)
	 {
	 	
		 document.getElementById("address117").value = '';
		 document.getElementById("address1Hindi17").value = '';
	    
	 }*/

	if (filladdress17.checked == true) {

		var copyAddress1 = document.getElementById("address117").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi17").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address118").value = address1;
		document.getElementById("address1Hindi18").value = address2;
	}
	/*    else if (filladdress17.checked == false)
		{
			
			document.getElementById("address118").value = '';
			document.getElementById("address1Hindi18").value = '';
		   
		}
		*/
	if (filladdress18.checked == true) {

		var copyAddress1 = document.getElementById("address118").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi8").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address119").value = address1;
		document.getElementById("address1Hindi19").value = address2;
	}
	/*  else if (filladdress18.checked == false)
	  {
	  	
		  document.getElementById("address119").value = '';
		  document.getElementById("address1Hindi19").value = '';
		 
	  }*/

	if (filladdress19.checked == true) {

		var copyAddress1 = document.getElementById("address119").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi19").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address120").value = address1;
		document.getElementById("address1Hindi20").value = address2;
	}
	/*   else if (filladdress19.checked == false)
	   {
	   	
		   document.getElementById("address120").value = '';
		   document.getElementById("address1Hindi20").value = '';
		  
	   }
	   */
	if (filladdress20.checked == true) {

		var copyAddress1 = document.getElementById("address120").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi20").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address121").value = address1;
		document.getElementById("address1Hindi21").value = address2;

	}
	/*   else if (filladdress20.checked == false)
	   {
	   	
		   document.getElementById("address121").value = '';
		   document.getElementById("address1Hindi21").value = '';
		  
	   }
	   */
	if (filladdress21.checked == true) {

		var copyAddress1 = document.getElementById("address121").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi21").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address122").value = address1;
		document.getElementById("address1Hindi22").value = address2;
	}
	/*    else if (filladdress21.checked == false)
		{
	    
			document.getElementById("address122").value = '';
			document.getElementById("address1Hindi22").value = '';
		   
		}*/

	if (filladdress22.checked == true) {

		var copyAddress1 = document.getElementById("address122").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi22").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address123").value = address1;
		document.getElementById("address1Hindi23").value = address2;
	}
	/* else if (filladdress22.checked == false)
	 {
	 	
		 document.getElementById("address123").value = '';
		 document.getElementById("address1Hindi23").value = '';
	    
	 }*/
	if (filladdress23.checked == true) {

		var copyAddress1 = document.getElementById("address123").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address1Hindi23").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address124").value = address1;
		document.getElementById("address1Hindi24").value = address2;
	}
	/*  else if (filladdress23.checked == false)
	  {
	  	
		  document.getElementById("address124").value = '';
		  document.getElementById("address1Hindi24").value = '';
		 
	  }*/
}





function fillAddressAboveParty2() {
	//alert("inside fill address function");
	var filladdressparty2 = document.getElementById("filladdressparty2");
	var filladdress1party2 = document.getElementById("filladdress1party2");
	var filladdress3party2 = document.getElementById("filladdress3party2");
	var filladdress4party2 = document.getElementById("filladdress4party2");
	var filladdress4party2 = document.getElementById("filladdress4party2");
	var filladdress6party2 = document.getElementById("filladdress6party2");
	var filladdress7party2 = document.getElementById("filladdress7party2");
	var filladdress8party2 = document.getElementById("filladdress8party2");
	var filladdress9party2 = document.getElementById("filladdress9party2");
	var filladdress10party2 = document.getElementById("filladdress10party2");
	var filladdress11party2 = document.getElementById("filladdress11party2");
	var filladdress12party2 = document.getElementById("filladdress12party2");
	var filladdress13party2 = document.getElementById("filladdress13party2");
	var filladdress14party2 = document.getElementById("filladdress14party2");
	var filladdress15party2 = document.getElementById("filladdress15party2");
	var filladdress16party2 = document.getElementById("filladdress16party2");
	var filladdress17party2 = document.getElementById("filladdress17party2");
	var filladdress18party2 = document.getElementById("filladdress18party2");
	var filladdress19party2 = document.getElementById("filladdress19party2");
	var filladdress20party2 = document.getElementById("filladdress20party2");
	var filladdress21party2 = document.getElementById("filladdress21party2");
	var filladdress22party2 = document.getElementById("filladdress22party2");
	var filladdress23party2 = document.getElementById("filladdress23party2");
	var filladdress24party2 = document.getElementById("filladdress24party2");
	if (filladdressparty2.checked == true) {

		var copyAddress1 = document.getElementById("address2").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address21").value = address1;
		document.getElementById("address2Hindi1").value = address2;

	}
	/* else if (filladdress.checked == false)
	 {
	 	
		 document.getElementById("address11").value = '';
		 document.getElementById("address1Hindi1").value = '';
	    
	 }*/

	if (filladdress1party2.checked == true) {

		var copyAddress1 = document.getElementById("address21").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi1").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address22").value = address1;
		document.getElementById("address2Hindi2").value = address2;
	}
	/* else if (filladdress1.checked == false)
	 {
	 	
		 document.getElementById("address12").value = '';
		 document.getElementById("address1Hindi2").value = '';
	    
	 }*/

	if (filladdress3party2.checked == true) {

		var copyAddress1 = document.getElementById("address22").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi2").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address23").value = address1;
		document.getElementById("address2Hindi3").value = address2;
	}
	/*  else if (filladdress2.checked == false)
	  {
	  	
		  document.getElementById("address13").value = '';
		  document.getElementById("address1Hindi3").value = '';
		 
	  }
	  */
	if (filladdress4party2.checked == true) {

		var copyAddress1 = document.getElementById("address23").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi3").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address24").value = address1;
		document.getElementById("address2Hindi4").value = address2;
	}
	/*   else if (filladdress3.checked == false)
	   {
	   	
		   document.getElementById("address14").value = '';
		   document.getElementById("address1Hindi4").value = '';
		  
	   }*/

	if (filladdress5party2.checked == true) {

		var copyAddress1 = document.getElementById("address24").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi4").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address25").value = address1;
		document.getElementById("address2Hindi5").value = address2;
	}
	/*else if (filladdress4.checked == false)
	{
		
		document.getElementById("address15").value = '';
		document.getElementById("address1Hindi5").value = '';
	   
	}*/

	if (filladdress6party2.checked == true) {

		var copyAddress1 = document.getElementById("address25").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi5").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;


		document.getElementById("address26").value = address1;
		document.getElementById("address2Hindi6").value = address2;

	}
	/*  else if (filladdress5.checked == false)
	  {
	 
		  document.getElementById("address16").value = '';
		  document.getElementById("address1Hindi6").value = '';
		 
	  }*/

	if (filladdress7party2.checked == true) {

		var copyAddress1 = document.getElementById("address26").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi6").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;


		document.getElementById("address27").value = address1;
		document.getElementById("address2Hindi7").value = address2;
	}
	/*  else if (filladdress6.checked == false)
	  {
	  	
		  document.getElementById("address17").value = '';
		  document.getElementById("address1Hindi7").value = '';
		 
	  }*/

	if (filladdress8party2.checked == true) {

		var copyAddress1 = document.getElementById("address27").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi7").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;


		document.getElementById("address28").value = address1;
		document.getElementById("address2Hindi8").value = address2;
	}
	/*   else if (filladdress7.checked == false)
	   {
	   	
		   document.getElementById("address18").value = '';
		   document.getElementById("address1Hindi8").value = '';
		  
	   }*/

	if (filladdress9party2.checked == true) {

		var copyAddress1 = document.getElementById("address28").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi8").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address29").value = address1;
		document.getElementById("address2Hindi9").value = address2;
	}
	/*   else if (filladdress8.checked == false)
	   {
	   	
		   document.getElementById("address19").value = '';
		   document.getElementById("address1Hindi9").value = '';
		  
	   }*/

	if (filladdress10party2.checked == true) {

		var copyAddress1 = document.getElementById("address29").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi9").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address210").value = address1;
		document.getElementById("address2Hindi10").value = address2;
	}
	/*  else if (filladdress9.checked == false)
	  {
	  	
		  document.getElementById("address110").value = '';
		  document.getElementById("address1Hindi10").value = '';
		 
	  }*/

	if (filladdress11party2.checked == true) {

		var copyAddress1 = document.getElementById("address210").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi10").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address211").value = address1;
		document.getElementById("address2Hindi11").value = address2;
	}
	/*    else if (filladdress10.checked == false)
		{
	    
			document.getElementById("address111").value = '';
			document.getElementById("address1Hindi11").value = '';
		   
		}*/

	if (filladdress12party2.checked == true) {

		var copyAddress1 = document.getElementById("address211").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi11").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address212").value = address1;
		document.getElementById("address2Hindi12").value = address2;
	}
	/*  else if (filladdress11.checked == false)
	  {
	  
		  document.getElementById("address112").value = '';
		  document.getElementById("address1Hindi12").value = '';
		 
	  }*/

	if (filladdress13party2.checked == true) {

		var copyAddress1 = document.getElementById("address212").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi12").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address213").value = address1;
		document.getElementById("address2Hindi13").value = address2;
	}
	/* else if (filladdress12.checked == false)
	 {
	 	
		 document.getElementById("address113").value = '';
		 document.getElementById("address1Hindi13").value = '';
	    
	 }*/

	if (filladdress14party2.checked == true) {

		var copyAddress1 = document.getElementById("address213").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi13").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address214").value = address1;
		document.getElementById("address2Hindi14").value = address2;
	}
	/*  else if (filladdress13.checked == false)
	  {
	  	
		  document.getElementById("address114").value = '';
		  document.getElementById("address1Hindi14").value = '';
		 
	  }*/

	if (filladdress15party2.checked == true) {

		var copyAddress1 = document.getElementById("address214").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi14").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address215").value = address1;
		document.getElementById("address2Hindi15").value = address2;
	}
	/*  else if (filladdress14.checked == false)
	  {
	  	
		  document.getElementById("address115").value = '';
		  document.getElementById("address1Hindi15").value = '';
		 
	  }*/

	if (filladdress16party2.checked == true) {

		var copyAddress1 = document.getElementById("address215").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi15").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address216").value = address1;
		document.getElementById("address2Hindi16").value = address2;
	}
	/*   else if (filladdress15.checked == false)
	   {
	   	
		   document.getElementById("address116").value = '';
		   document.getElementById("address1Hindi16").value = '';
		  
	   }*/

	if (filladdress17party2.checked == true) {

		var copyAddress1 = document.getElementById("address216").value;
		var copyAddress2 = "न";
	/*	var copyAddress2 = document.getElementById("address2Hindi16").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address217").value = address1;
		document.getElementById("address2Hindi17").value = address2;
	}
	/* else if (filladdress16.checked == false)
	 {
	 	
		 document.getElementById("address117").value = '';
		 document.getElementById("address1Hindi17").value = '';
	    
	 }*/

	if (filladdress18party2.checked == true) {

		var copyAddress1 = document.getElementById("address217").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi17").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address218").value = address1;
		document.getElementById("address2Hindi18").value = address2;
	}
	/*    else if (filladdress17.checked == false)
		{
			
			document.getElementById("address118").value = '';
			document.getElementById("address1Hindi18").value = '';
		   
		}
		*/
	if (filladdress19party2.checked == true) {

		var copyAddress1 = document.getElementById("address218").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi8").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address219").value = address1;
		document.getElementById("address2Hindi19").value = address2;
	}
	/*  else if (filladdress18.checked == false)
	  {
	  	
		  document.getElementById("address119").value = '';
		  document.getElementById("address1Hindi19").value = '';
		 
	  }*/

	if (filladdress20party2.checked == true) {

		var copyAddress1 = document.getElementById("address219").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi19").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address220").value = address1;
		document.getElementById("address2Hindi20").value = address2;
	}
	/*   else if (filladdress19.checked == false)
	   {
	   	
		   document.getElementById("address120").value = '';
		   document.getElementById("address1Hindi20").value = '';
		  
	   }
	   */
	if (filladdress21party2.checked == true) {

		var copyAddress1 = document.getElementById("address220").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi20").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address221").value = address1;
		document.getElementById("address2Hindi21").value = address2;

	}
	/*   else if (filladdress20.checked == false)
	   {
	   	
		   document.getElementById("address121").value = '';
		   document.getElementById("address1Hindi21").value = '';
		  
	   }
	   */
	if (filladdress22party2.checked == true) {

		var copyAddress1 = document.getElementById("address221").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi21").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address222").value = address1;
		document.getElementById("address2Hindi22").value = address2;
	}
	/*    else if (filladdress21.checked == false)
		{
	    
			document.getElementById("address122").value = '';
			document.getElementById("address1Hindi22").value = '';
		   
		}*/

	if (filladdress23party2.checked == true) {

		var copyAddress1 = document.getElementById("address222").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi22").value;*/

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address223").value = address1;
		document.getElementById("address2Hindi23").value = address2;
	}
	/* else if (filladdress22.checked == false)
	 {
	 	
		 document.getElementById("address123").value = '';
		 document.getElementById("address1Hindi23").value = '';
	    
	 }*/
	if (filladdress24party2.checked == true) {

		var copyAddress1 = document.getElementById("address223").value;
		var copyAddress2 = "न";
		/*var copyAddress2 = document.getElementById("address2Hindi23").value;*/


		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("address224").value = address1;
		document.getElementById("address2Hindi24").value = address2;
	}
	/*  else if (filladdress23.checked == false)
	  {
	  	
		  document.getElementById("address124").value = '';
		  document.getElementById("address1Hindi24").value = '';
		 
	  }*/
}

function relativeNameSame1() {
	//alert("Inside relative name");
	var relativeName0 = document.getElementById("relativeName0");
	var relativeName1 = document.getElementById("relativeName1_1");
	var relativeName2 = document.getElementById("relativeName2_1");
	var relativeName3 = document.getElementById("relativeName3_1");
	var relativeName4 = document.getElementById("relativeName4_1");
	var relativeName5 = document.getElementById("relativeName5_1");
	var relativeName6 = document.getElementById("relativeName6_1");
	var relativeName7 = document.getElementById("relativeName7_1");
	var relativeName8 = document.getElementById("relativeName8_1");
	var relativeName9 = document.getElementById("relativeName9_1");




	if (relativeName0.checked == true) {

		var copyAddress1 = document.getElementById("relativeName1").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName11").value = address1;
		document.getElementById("relativeName1Hindi1").value = address2;

	}
	if (relativeName1.checked == true) {

		var copyAddress1 = document.getElementById("relativeName11").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi1").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName12").value = address1;
		document.getElementById("relativeName1Hindi2").value = address2;

	}
	if (relativeName2.checked == true) {

		var copyAddress1 = document.getElementById("relativeName12").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi2").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName13").value = address1;
		document.getElementById("relativeName1Hindi3").value = address2;

	}
	if (relativeName3.checked == true) {

		var copyAddress1 = document.getElementById("relativeName13").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi3").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName14").value = address1;
		document.getElementById("relativeName1Hindi4").value = address2;

	}
	if (relativeName4.checked == true) {

		var copyAddress1 = document.getElementById("relativeName14").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi4").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName15").value = address1;
		document.getElementById("relativeName1Hindi5").value = address2;

	}
	if (relativeName5.checked == true) {

		var copyAddress1 = document.getElementById("relativeName15").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi5").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName16").value = address1;
		document.getElementById("relativeName1Hindi6").value = address2;

	}
	if (relativeName6.checked == true) {

		var copyAddress1 = document.getElementById("relativeName16").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi6").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName17").value = address1;
		document.getElementById("relativeName1Hindi7").value = address2;

	}
	if (relativeName7.checked == true) {

		var copyAddress1 = document.getElementById("relativeName17").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi7").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName18").value = address1;
		document.getElementById("relativeName1Hindi8").value = address2;

	}
	if (relativeName8.checked == true) {

		var copyAddress1 = document.getElementById("relativeName18").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi8").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName19").value = address1;
		document.getElementById("relativeName1Hindi9").value = address2;

	}
	if (relativeName9.checked == true) {

		var copyAddress1 = document.getElementById("relativeName19").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi9").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName110").value = address1;
		document.getElementById("relativeName1Hindi10").value = address2;

	}

}







// for putting party 2 relative name same



function relativeNameSame2() {
	var relativeName0 = document.getElementById("relativeName0_2");
	var relativeName1 = document.getElementById("relativeName1_2");
	var relativeName2 = document.getElementById("relativeName2_2");
	var relativeName3 = document.getElementById("relativeName3_2");
	var relativeName4 = document.getElementById("relativeName4_2");
	var relativeName5 = document.getElementById("relativeName5_2");
	var relativeName6 = document.getElementById("relativeName6_2");
	var relativeName7 = document.getElementById("relativeName7_2");
	var relativeName8 = document.getElementById("relativeName8_2");
	var relativeName9 = document.getElementById("relativeName9_2");



	if (relativeName0.checked == true) {

		var copyAddress1 = document.getElementById("relativeName2").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName21").value = address1;
		document.getElementById("relativeName2Hindi1").value = address2;

	}
	if (relativeName1.checked == true) {

		var copyAddress1 = document.getElementById("relativeName21").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi1").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName22").value = address1;
		document.getElementById("relativeName2Hindi2").value = address2;

	}
	if (relativeName2.checked == true) {

		var copyAddress1 = document.getElementById("relativeName22").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi2").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName23").value = address1;
		document.getElementById("relativeName2Hindi3").value = address2;

	}
	if (relativeName3.checked == true) {

		var copyAddress1 = document.getElementById("relativeName23").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi3").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName24").value = address1;
		document.getElementById("relativeName2Hindi4").value = address2;

	}
	if (relativeName4.checked == true) {

		var copyAddress1 = document.getElementById("relativeName24").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi4").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName25").value = address1;
		document.getElementById("relativeName2Hindi5").value = address2;

	}
	if (relativeName5.checked == true) {

		var copyAddress1 = document.getElementById("relativeName25").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi5").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName26").value = address1;
		document.getElementById("relativeName2Hindi6").value = address2;

	}
	if (relativeName6.checked == true) {

		var copyAddress1 = document.getElementById("relativeName26").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi6").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName27").value = address1;
		document.getElementById("relativeName2Hindi7").value = address2;

	}
	if (relativeName7.checked == true) {

		var copyAddress1 = document.getElementById("relativeName27").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi7").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName28").value = address1;
		document.getElementById("relativeName2Hindi8").value = address2;

	}
	if (relativeName8.checked == true) {

		var copyAddress1 = document.getElementById("relativeName28").value;
		var copyAddress2 = document.getElementById("relativeName2Hindi8").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName29").value = address1;
		document.getElementById("relativeName2Hindi9").value = address2;

	}
	if (relativeName9.checked == true) {

		var copyAddress1 = document.getElementById("relativeName19").value;
		var copyAddress2 = document.getElementById("relativeName1Hindi9").value;

		var address1 = copyAddress1;
		var address2 = copyAddress2;

		document.getElementById("relativeName210").value = address1;
		document.getElementById("relativeName2Hindi10").value = address2;

	}

}




function casteSame() {

	var caste0 = document.getElementById("caste1_0");
	var caste1 = document.getElementById("caste1_1");
	var caste2 = document.getElementById("caste1_2");
	var caste3 = document.getElementById("caste1_3");
	var caste4 = document.getElementById("caste1_4");
	var caste5 = document.getElementById("caste1_5");
	var caste6 = document.getElementById("caste1_6");
	var caste7 = document.getElementById("caste1_7");
	var caste8 = document.getElementById("caste1_8");
	var caste9 = document.getElementById("caste1_9");


	if (caste0.checked == true) {

		var copyAddress1 = document.getElementById("caste1").value;
		var address1 = copyAddress1;
		document.getElementById("caste11").value = address1;


	}

	if (caste1.checked == true) {

		var copyAddress1 = document.getElementById("caste11").value;
		var address1 = copyAddress1;
		document.getElementById("caste12").value = address1;


	}

	if (caste2.checked == true) {

		var copyAddress1 = document.getElementById("caste12").value;
		var address1 = copyAddress1;
		document.getElementById("caste13").value = address1;


	}

	if (caste3.checked == true) {

		var copyAddress1 = document.getElementById("caste13").value;
		var address1 = copyAddress1;
		document.getElementById("caste14").value = address1;


	}

	if (caste4.checked == true) {

		var copyAddress1 = document.getElementById("caste14").value;
		var address1 = copyAddress1;
		document.getElementById("caste15").value = address1;


	}

	if (caste5.checked == true) {

		var copyAddress1 = document.getElementById("caste15").value;
		var address1 = copyAddress1;
		document.getElementById("caste16").value = address1;


	}

	if (caste6.checked == true) {

		var copyAddress1 = document.getElementById("caste16").value;
		var address1 = copyAddress1;
		document.getElementById("caste17").value = address1;


	}

	if (caste7.checked == true) {

		var copyAddress1 = document.getElementById("caste17").value;
		var address1 = copyAddress1;
		document.getElementById("caste18").value = address1;


	}

	if (caste8.checked == true) {

		var copyAddress1 = document.getElementById("caste18").value;
		var address1 = copyAddress1;
		document.getElementById("caste19").value = address1;


	}

	if (caste9.checked == true) {

		var copyAddress1 = document.getElementById("caste19").value;
		var address1 = copyAddress1;
		document.getElementById("caste110").value = address1;

	}
}

//For ward name json file 
function onCheckEnglishWardName(ward) {
	engWords = ward;
	
	//Call json
	var xmlhttp = new XMLHttpRequest();

	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {

			var text1 = document.getElementById(engWords).value;
			text1=text1.toUpperCase();
			var myArr = JSON.parse(xmlhttp.responseText);
			var flag = "false";
			if (myArr[0].hasOwnProperty(text1)) {
				flag = "true";
			}
			// Condition true
			if (flag == "true") {
				document.getElementById('wardNameHindi').value = myArr[0][text1];
				//showIt1(myArr[0][text1]);
			} 
			
			else  //Condition false
			{
				//Translate words
				var text = document.getElementById(engWords).value;
				var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
				var source = "en";
				var dest = "hi";
				var url = 'https://www.googleapis.com/language/translate/v2?';
				url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt&q=' + text;
				var script = document.createElement('script');
				script.type = 'text/javascript';
				script.src = url;
				document.getElementsByTagName('head')[0].appendChild(script);
			}
		}
	};
	//request.onreadystatechange = myFunction;
	xmlhttp.open("GET", "staticResources/json/wardName.json", true);
	xmlhttp.send();
}

//For Party1 name json file 
function onCheckEnglishPartyName1(party1,partyHindi) {
	engWords = party1;
	
	//Call json
	var xmlhttp = new XMLHttpRequest();

	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {

			var text1 = document.getElementById(engWords).value;
			text1=text1.toUpperCase()
			var myArr = JSON.parse(xmlhttp.responseText);
			var flag = "false";
			if (myArr[0].hasOwnProperty(text1)) {
				flag = "true";
			}
			// Condition true
			if (flag == "true") {
				document.getElementById(partyHindi).value = myArr[0][text1];
				//showIt1(myArr[0][text1]);
			} 
			
			else  //Condition false
			{
				//Translate words
				var text = document.getElementById(engWords).value;
				var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
				var source = "en";
				var dest = "hi";
				var url = 'https://www.googleapis.com/language/translate/v2?';
				url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt&q=' + text;
				var script = document.createElement('script');
				script.type = 'text/javascript';
				script.src = url;
				document.getElementsByTagName('head')[0].appendChild(script);
			}
		}
	};
	//request.onreadystatechange = myFunction;
	xmlhttp.open("GET", "staticResources/json/partyName.json", false);
	xmlhttp.send();
}


//traslating through json file if exist other wise traslate through google api
function onCheckEnglishPartyName2(party1,partyHindi) {
	engWords = party1;
	
	//Call json
	var xmlhttp = new XMLHttpRequest();

	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {

			var text1 = document.getElementById(engWords).value;
			text1=text1.toUpperCase()
			var myArr = JSON.parse(xmlhttp.responseText);
			var flag = "false";
			if (myArr[0].hasOwnProperty(text1)) {
				flag = "true";
			}
			// Condition true
			if (flag == "true") {
				document.getElementById(partyHindi).value = myArr[0][text1];
				//showIt1(myArr[0][text1]);
			} 
			
			else  //Condition false
			{
				//Translate words
				var text = document.getElementById(engWords).value;
				var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
				var source = "en";
				var dest = "hi";
				var url = 'https://www.googleapis.com/language/translate/v2?';
				url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt&q=' + text;
				var script = document.createElement('script');
				script.type = 'text/javascript';
				script.src = url;
				document.getElementsByTagName('head')[0].appendChild(script);
			}
		}
	};
	//request.onreadystatechange = myFunction;
	xmlhttp.open("GET", "staticResources/json/partyName.json", true);
	xmlhttp.send();
}


//traslating through json file if exist other wise traslate through google api
function onCheckEnglishRelativeName1(relative1,relative1Hindi) {
	engWords = relative1;
	
	//Call json
	var xmlhttp = new XMLHttpRequest();

	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {

			var text1 = document.getElementById(engWords).value;
			text1=text1.toUpperCase()
			var myArr = JSON.parse(xmlhttp.responseText);
			var flag = "false";
			if (myArr[0].hasOwnProperty(text1)) {
				flag = "true";
			}
			// Condition true
			if (flag == "true") {
				document.getElementById(relative1Hindi).value = myArr[0][text1];
				//showIt1(myArr[0][text1]);
			} 
			
			else  //Condition false
			{
				//Translate words
				var text = document.getElementById(engWords).value;
				var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
				var source = "en";
				var dest = "hi";
				var url = 'https://www.googleapis.com/language/translate/v2?';
				url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt&q=' + text;
				var script = document.createElement('script');
				script.type = 'text/javascript';
				script.src = url;
				document.getElementsByTagName('head')[0].appendChild(script);
			}
		}
	};
	//request.onreadystatechange = myFunction;
	xmlhttp.open("GET", "staticResources/json/partyName.json", true);
	xmlhttp.send();
}



//traslating through json file if exist other wise traslate through google api
function onCheckEnglishRelativeName2(relative1,relative1Hindi) {
	engWords = relative1;
	
	//Call json
	var xmlhttp = new XMLHttpRequest();

	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {

			var text1 = document.getElementById(engWords).value;
			text1=text1.toUpperCase()
			var myArr = JSON.parse(xmlhttp.responseText);
			var flag = "false";
			if (myArr[0].hasOwnProperty(text1)) {
				flag = "true";
			}
			// Condition true
			if (flag == "true") {
				document.getElementById(relative1Hindi).value = myArr[0][text1];
				//showIt1(myArr[0][text1]);
			} 
			
			else  //Condition false
			{
				//Translate words
				var text = document.getElementById(engWords).value;
				var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
				var source = "en";
				var dest = "hi";
				var url = 'https://www.googleapis.com/language/translate/v2?';
				url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt&q=' + text;
				var script = document.createElement('script');
				script.type = 'text/javascript';
				script.src = url;
				document.getElementsByTagName('head')[0].appendChild(script);
			}
		}
	};
	//request.onreadystatechange = myFunction;
	xmlhttp.open("GET", "staticResources/json/partyName.json", true);
	xmlhttp.send();
}


//For Check JSON
function onCheckEnglish(engWord) {
	engWords = engWord;
	var district = document.getElementById('district');
	
if(district.value=='BalodaBazar'){
var url = "staticResources/json/BalodaBazar.json";
}else if(district.value=='Balod'){
var url = "staticResources/json/Balod.json";
}
else if(district.value=='Bastar'){
var url = "staticResources/json/Bastar.json";
}
else if(district.value=='Bemetara'){
var url = "staticResources/json/Bemetara.json";
}
else if(district.value=='Bilaspur'){
var url = "staticResources/json/Bilaspur.json";
}
else if(district.value=='Dantewada'){
var url = "staticResources/json/Dantewada.json";
}
else if(district.value=='Dhamtari'){
var url = "staticResources/json/Dhamtari.json";
}
else if(district.value=='Durg'){
var url = "staticResources/json/Durg.json";
}
else if(district.value=='Gariyaband'){
var url = "staticResources/json/Gariyaband.json";
}
else if(district.value=='JanjgirChampa'){
var url = "staticResources/json/JanjgirChampa.json";
}
else if(district.value=='Jashpur'){
var url = "staticResources/json/Jashpur.json";
}
else if(district.value=='Kanker'){
var url = "staticResources/json/Kanker.json";
}
else if(district.value=='Korba'){
var url = "staticResources/json/Korba.json";
}
else if(district.value=='Koriya'){
var url = "staticResources/json/Koriya.json";
}
else if(district.value=='Mahasamund'){
var url = "staticResources/json/Mahasamund.json";
}
else if(district.value=='Mungeli'){
var url = "staticResources/json/Mungeli.json";
}
else if(district.value=='Raigarh'){
var url = "staticResources/json/Raigarh.json";
}
else if(district.value=='Raipur'){
var url = "staticResources/json/Raipur.json";
}
else if(district.value=='Rajnandgaon'){
var url = "staticResources/json/Rajnandgaon.json";
}
else if(district.value=='Kawardha'){
var url = "staticResources/json/Kawardha.json";
}else if(district.value=='Sarguja'){
var url = "staticResources/json/Sarguja.json";
}
	
	//Call json
	var xmlhttp = new XMLHttpRequest();

	xmlhttp.onreadystatechange = function() {
		if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {

			var text1 = document.getElementById(engWords).value;
			var myArr = JSON.parse(xmlhttp.responseText);
			var flag = "false";
			if (myArr[0].hasOwnProperty(text1)) {
				flag = "true";
			}
			// Condition true
			if (flag == "true") {
				document.getElementById('villageNameHindi').value = myArr[0][text1];
				//showIt1(myArr[0][text1]);
			} 
			
			else  //Condition false
			{
				//Translate words
				var text = document.getElementById(engWords).value;
				var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
				var source = "en";
				var dest = "hi";
				var url = 'https://www.googleapis.com/language/translate/v2?';
				url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt&q=' + text;
				var script = document.createElement('script');
				script.type = 'text/javascript';
				script.src = url;
				document.getElementsByTagName('head')[0].appendChild(script);
			}
		}
	};
	//request.onreadystatechange = myFunction;
	xmlhttp.open("GET", url, true);
	xmlhttp.send();



}
//Virtual Keyboard
function virtualKeyboard(engWord) {
	document.getElementById('confirmVirtualKeyboard').style.display = "block";
	hindiConvert = engWord;

}


var IsValid = false;
var IsCaps = false;
var IsShift = false;

var VirtualKey = {
	'113': 'ौ', '119': 'ै', '101': 'ा', '114': 'ी', '116': 'ू', '121': 'ब', '117': 'ह', '105': 'ग', '111': 'द', '112': 'ज',
	'97': 'ो', '115': 'े', '100': '्', '102': 'ि', '103': 'ु', '104': 'प', '106': 'र', '107': 'क', '108': 'त',
	'122': '', '120': 'ं', '99': 'म', '118': 'न', '98': 'व', '110': 'ल', '109': 'स',
	'81': 'औ', '87': 'ऐ', '69': 'आ', '82': 'ई', '84': 'ऊ', '89': 'भ', '85': 'ङ', '73': 'घ', '79': 'ध', '80': 'झ',
	'65': 'ओ', '83': 'ए', '68': 'अ', '70': 'इ', '71': 'उ', '72': 'फ', '74': 'ऱ', '75': 'ख', '76': 'थ',
	'90': '', '88': 'ँ', '67': 'ण', '86': '', '66': '', '78': 'ळ', '77': 'श',
	'96': '`', '49': '1', '50': '2', '51': '3', '52': '4', '53': '5', '54': '6', '55': '7', '56': '8', '57': '9', '48': '0', '45': '-', '61': 'ृ', '92': 'ॉ',
	'91': 'ड', '93': '़',
	'59': 'च', '39': 'ट',
	'44': ',', '46': '.', '47': 'य',
	'126': '', '33': 'ऍ', '64': 'ॅ', '35': '्', '36': 'र्', '37': 'ज्ञ', '94': 'त्र', '38': 'क्ष', '42': 'श्र', '40': '(', '41': ')', '95': 'ः', '43': 'ॠ', '124': 'ऑ',
	'123': 'ढ', '125': 'ञ',
	'58': 'छ', '34': 'ठ',
	'60': 'ष', '62': '।', '63': 'य़',
	'32': ' '
};

var VirtualKeyCaps = {
	'113': 'ौ', '119': 'ै', '101': 'ा', '114': 'ी', '116': 'ू', '121': 'ब', '117': 'ह', '105': 'ग', '111': 'द', '112': 'ज',
	'97': 'ो', '115': 'े', '100': '्', '102': 'ि', '103': 'ु', '104': 'प', '106': 'र', '107': 'क', '108': 'त',
	'122': '', '120': 'ं', '99': 'म', '118': 'न', '98': 'व', '110': 'ल', '109': 'स',
	'81': 'औ', '87': 'ऐ', '69': 'आ', '82': 'ई', '84': 'ऊ', '89': 'भ', '85': 'ङ', '73': 'घ', '79': 'ध', '80': 'झ',
	'65': 'ओ', '83': 'ए', '68': 'अ', '70': 'इ', '71': 'उ', '72': 'फ', '74': 'ऱ', '75': 'ख', '76': 'थ',
	'90': '', '88': 'ँ', '67': 'ण', '86': '', '66': '', '78': 'ळ', '77': 'श',
	'96': '', '49': 'ऍ', '50': 'ॅ', '51': '्', '52': 'र्', '53': 'ज्ञ', '54': 'त्र', '55': 'क्ष', '56': 'श्र', '57': '(', '48': ')', '45': 'ः', '61': 'ॠ', '92': 'ऑ',
	'91': 'ढ', '93': 'ञ',
	'59': 'छ', '39': 'ठ',
	'44': 'ष', '46': '।', '47': 'य़',
	'126': '', '33': '1', '64': '2', '35': '3', '36': '4', '37': '5', '94': '6', '38': '7', '42': '8', '40': '9', '41': '0', '95': '-', '43': 'ृ', '124': 'ॉ',
	'123': 'ड', '125': '़',
	'58': 'च', '34': 'ट',
	'60': ',', '62': '.', '63': 'य',
	'32': ' '
};

var LeftButton = {
	'81': '31', '87': '51', '69': '71', '82': '91', '84': '111', '89': '131', '85': '151', '73': '171', '79': '191', '80': '211',
	'65': '37', '83': '57', '68': '77', '70': '97', '71': '117', '72': '137', '74': '157', '75': '177', '76': '197',
	'90': '47', '88': '67', '67': '87', '86': '107', '66': '127', '78': '147', '77': '167',
	'96': '0', '49': '20', '50': '40', '51': '60', '52': '80', '53': '100', '54': '120', '55': '140', '56': '160', '57': '180', '48': '200', '189': '220', '187': '240', '220': '260',
	'192': '0', '33': '20', '64': '40', '35': '60', '36': '80', '37': '100', '94': '120', '38': '140', '42': '160', '40': '180', '41': '200', '95': '220', '43': '240', '124': '260',
	'219': '231', '221': '251',
	'186': '217', '222': '237',
	'188': '187', '190': '207', '191': '227',
	'32': ' '
};

var TopButton = {
	'81': '20', '87': '20', '69': '20', '82': '20', '84': '20', '89': '20', '85': '20', '73': '20', '79': '20', '80': '20',
	'65': '40', '83': '40', '68': '40', '70': '40', '71': '40', '72': '40', '74': '40', '75': '40', '76': '40',
	'90': '60', '88': '60', '67': '60', '86': '60', '66': '60', '78': '60', '77': '60',
	'96': '0', '49': '0', '50': '0', '51': '0', '52': '0', '53': '0', '54': '0', '55': '0', '56': '0', '57': '0', '48': '0', '189': '0', '187': '0', '220': '0',
	'192': '0', '33': '0', '64': '0', '35': '0', '36': '0', '37': '0', '94': '0', '38': '0', '42': '0', '40': '0', '41': '0', '95': '0', '43': '0', '124': '0',
	'219': '20', '221': '20',
	'186': '40', '222': '40',
	'188': '60', '190': '60', '191': '60',
	'32': ' '
};

var ValidButton = {
	'81': '1', '87': '1', '69': '1', '82': '1', '84': '1', '89': '1', '85': '1', '73': '1', '79': '1', '80': '1',
	'65': '1', '83': '1', '68': '1', '70': '1', '71': '1', '72': '1', '74': '1', '75': '1', '76': '1',
	'90': '1', '88': '1', '67': '1', '86': '1', '66': '1', '78': '1', '77': '1',
	'96': '0', '49': '0', '50': '0', '51': '0', '52': '0', '53': '0', '54': '0', '55': '0', '56': '0', '57': '0', '48': '0', '189': '0', '187': '0', '220': '0',
	'192': '0', '33': '0', '64': '0', '35': '0', '36': '0', '37': '0', '94': '0', '38': '0', '42': '0', '40': '0', '41': '0', '95': '0', '43': '0', '124': '0',
	'219': '1', '221': '1',
	'186': '1', '222': '1',
	'188': '1', '190': '1', '191': '1',
	'32': ' ',
	'8': '1', '9': '1', '13': '1', '16': '1', '20': '1', '46': '1'
};

function checkCode(evt) {
	var kcode = 0;

	if (document.all) {
		var evt = window.event;
		kcode = evt.keyCode;
	}
	else kcode = evt.which;

	if (ValidButton[kcode]) { ButtonDown(kcode); IsValid = true; } else { IsValid = false; };
}

function reset() {
	if (!IsCaps && !IsShift) {
		document.getElementById('normal').style.visibility = "visible";
		document.getElementById('shift').style.visibility = "hidden";
		document.getElementById('caps').style.visibility = "hidden";
	}
	else if (IsCaps && !IsShift) {
		document.getElementById('normal').style.visibility = "hidden";
		document.getElementById('shift').style.visibility = "hidden";
		document.getElementById('caps').style.visibility = "visible";

		document.getElementById('capsS').style.visibility = "visible";
	}
	else if (!IsCaps && IsShift) {
		document.getElementById('normal').style.visibility = "hidden";
		document.getElementById('shift').style.visibility = "visible";
		document.getElementById('caps').style.visibility = "hidden";
	}
	else if (IsCaps && IsShift) {
		document.getElementById('normal').style.visibility = "visible";
		document.getElementById('shift').style.visibility = "hidden";
		document.getElementById('caps').style.visibility = "hidden";

		document.getElementById('capsS').style.visibility = "visible";
	}
}

function restoreCode(evt) {
	var kcode = 0;

	if (document.all) {
		var evt = window.event;
		kcode = evt.keyCode;
	}
	else kcode = evt.which;

	ButtonUp(kcode);
}

function writeKeyPressed(evt) {
	var kcode = 0;

	if (document.all) {
		var evt = window.event;
		kcode = evt.keyCode;
	}
	else kcode = evt.which;

	InsertChar('k', kcode);

	return false;
};

function InsertChar(mode, c) {
	var TempStr = '';

	if ((c >= 65 && c <= 90) && !IsShift) {
		IsCaps = true;
	}
	else if ((c >= 97 && c <= 122) && IsShift) {
		IsCaps = true;
	}
	else if ((c >= 65 && c <= 90) || (c >= 97 && c <= 122)) {
		IsCaps = false;
	}
	reset();

	if (!IsCaps && !IsShift) {
		TempStr = VirtualKey[c];
	}
	else if (IsCaps && !IsShift) {
		TempStr = VirtualKeyCaps[c];
	}
	else if (!IsCaps && IsShift) {
		TempStr = VirtualKey[c];
	}
	else if (IsCaps && IsShift) {
		if (mode == 'k') {
			TempStr = VirtualKeyCaps[c];
		}
		else if (mode == 'm') {
			TempStr = VirtualKey[c];
		}
		else {
			document.getElementById('txtHindi').value = c + ' ' + IsCaps + ' ' + IsShift + ' ' + mode;
		}
	}

	if (TempStr != undefined)

		document.getElementById(hindiConvert).value = document.getElementById(hindiConvert).value + TempStr;
	document.getElementById(hindiConvert).focus();

	//	self.parent.updateText(document.getElementById('txtHindi').value);
}

function ButtonDown(c) {
	if (c == 8) {
		document.getElementById('bSpace').style.visibility = "visible";
	}
	else if (c == 9) {
		document.getElementById('tab').style.visibility = "visible";
	}
	else if (c == 13) {
		document.getElementById('enter').style.visibility = "visible";
	}
	else if (c == 16) {
		IsShift = true;
		document.getElementById('ShiftL').style.visibility = "visible";
		document.getElementById('ShiftR').style.visibility = "visible";
	}
	else if (c == 20) {
		IsCaps = !IsCaps;
		document.getElementById('capsS').style.visibility = "visible";
	}
	else if (c == 32) {
		document.getElementById('Space').style.visibility = "visible";
	}
	else if (c == 46) {
		document.getElementById('delete').style.visibility = "visible";
	}
	else {
		document.getElementById('Butt').style.left = LeftButton[c] + 'px';
		document.getElementById('Butt').style.top = TopButton[c] + 'px';
		document.getElementById('Butt').style.visibility = "visible";
	}
	reset();
}

function ButtonUp(c) {
	if (c == 16) {
		IsShift = false;
	}

	reset();

	document.getElementById('Butt').style.visibility = "hidden";
	document.getElementById('Space').style.visibility = "hidden";
	document.getElementById('bSpace').style.visibility = "hidden";
	document.getElementById('delete').style.visibility = "hidden";
	document.getElementById('enter').style.visibility = "hidden";
	document.getElementById('tab').style.visibility = "hidden";
	if (!IsShift) {
		document.getElementById('ShiftL').style.visibility = "hidden";
		document.getElementById('ShiftR').style.visibility = "hidden";
	}
	if (!IsCaps) {
		document.getElementById('capsS').style.visibility = "hidden";
	}

	document.getElementById('txtHindi').focus();
}

function Shift() {
	if (document.getElementById('normal').style.visibility == "visible") {
		document.getElementById('normal').style.visibility = "hidden";
		document.getElementById('shift').style.visibility = "visible";
	}
	else {
		document.getElementById('normal').style.visibility = "visible";
		document.getElementById('shift').style.visibility = "hidden";
	}
}


function virtualKeyboardclose() {
	document.getElementById('confirmVirtualKeyboard').style.display = "none";
}


