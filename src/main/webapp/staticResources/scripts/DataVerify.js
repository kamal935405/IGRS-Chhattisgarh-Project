var request, pos, fileId, noteCount, corrCount, currentNote, currentCorr, currentSno, currentAlloteeName,  sno, file, trackColumnNames;
var count=0;
var count2=0;
var countparty=0;
var countparty2=0;
var party=0;
var party2=0;
function viewFileForVerify(pos, sno, right, name, district, subDistrict) {
 count=0;
 count2=0;
 countparty=0;
 countparty2=0;
 party=0;
 party2=0;
    
	//update by ankush
	if (district == 'Select' || district == '') {
		alert('something wrong ! login again..');
		return;
	}
  setDatalistDistrictwise(district);

	updateFile(pos, sno, 2, district, subDistrict);
	file = pos;
	currentSno = sno;
	currentAlloteeName = name;
	if (right == 1) {
		var url = "viewFileForVerify?id=" + pos + "&sno=" + sno
			+ "&district=" + district + "&prFlage=null&name=" + name + "&subDistrict=" + subDistrict;
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		document.getElementById('id01').style.display = 'block';
		document.getElementById('noteDiv').innerHTML = '<p style="margin-top: 5%; font-size: 22px; font-family: cambria; text-align: center;">Opening Notesheet...</p>';
		/* document.getElementById('corrDiv').innerHTML = '<p style="margin-top: 5%; font-size: 22px; font-family: cambria; text-align: center;">Opening Correspondence...</p>'; */
		try {
			request.onreadystatechange = setFile;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
		}
	}
}

function setFile() {
	if (request.readyState == 4) {
		$(fileNum).val(file);
		$(fileNumA).val(file);
		$(autoPPONo1).val(file);
		$(autoPPONo).val(file);
		var data = request.responseText.split('<@>');
		fileId = data[0];
		noteCount = data[1];
		var notePage = document.getElementById('notePage');
		for (var i = 0; i < noteCount; i++) {
			if (i == 0)
				notePage.innerHTML = '<option value="Select">Select</option>';
			else {

				notePage.innerHTML = notePage.innerHTML
					+ '<option value="' + i + '">' + i + '</option>'
			}
		}
		var pages = '<p style="text-align: center; font-family: cambria; font-size: 14px; color: #ffffff;">Go To Page:</p><select style="width: 50px; height: 15px;" name="notePage"><option value="Select">Select</option></select>';
		currentNote = 1;
		getPage('noteDiv', 1);

	}

}


function setDatalistDistrictwise(district){
/*alert(district);*/
	
if(district=='BalodaBazar'){
var url = "staticResources/json/BalodaBazar.json";
}else if(district=='Balod'){
var url = "staticResources/json/Balod.json";
}
else if(district=='Bastar'){
var url = "staticResources/json/Bastar.json";
}
else if(district=='Bemetara'){
var url = "staticResources/json/Bemetara.json";
}
else if(district=='Bilaspur'){
var url = "staticResources/json/Bilaspur.json";
}
else if(district=='Dantewada'){
var url = "staticResources/json/Dantewada.json";
}
else if(district=='Dhamtari'){
var url = "staticResources/json/Dhamtari.json";
}
else if(district=='Durg'){
var url = "staticResources/json/Durg.json";
}
else if(district=='Gariyaband'){
var url = "staticResources/json/Gariyaband.json";
}
else if(district=='JanjgirChampa'){
var url = "staticResources/json/JanjgirChampa.json";
}
else if(district=='Jashpur'){
var url = "staticResources/json/Jashpur.json";
}
else if(district=='Kanker'){
var url = "staticResources/json/Kanker.json";
}
else if(district=='Korba'){
var url = "staticResources/json/Korba.json";
}
else if(district=='Koriya'){
var url = "staticResources/json/Koriya.json";
}
else if(district=='Mahasamund'){
var url = "staticResources/json/Mahasamund.json";
}
else if(district=='Mungeli'){
var url = "staticResources/json/Mungeli.json";
}
else if(district=='Raigarh'){
var url = "staticResources/json/Raigarh.json";
}
else if(district=='Raipur'){
var url = "staticResources/json/Raipur.json";
}
else if(district=='Rajnandgaon'){
var url = "staticResources/json/Rajnandgaon.json";
}
else if(district=='Kawardha'){
var url = "staticResources/json/Kawardha.json";
}else if(district=='Sarguja'){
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



}

function nexPre(type, opr) {
	if (type == 'noteDiv') {
		if (opr == 'pre' && currentNote != 1)
			currentNote = currentNote - 1;
		if (opr == 'nex' && currentNote < (noteCount - 1))
			currentNote = currentNote + 1;
		getPage(type, currentNote);
	} else {
		if (opr == 'pre' && currentCorr != 1)
			currentCorr = currentCorr - 1;
		if (opr == 'nex' && currentCorr < (corrCount - 1))
			currentCorr = currentCorr + 1;
		getPage(type, currentCorr);
	}
	setPageList();
}
function getPage(type, page) { 
	var div = document.getElementById(type);
	if (page == 'self') {
		page = parseInt(document.getElementById(type).value);
		if (type == 'notePage')
			div = document.getElementById('noteDiv');

	}
	if (type == 'noteDiv' || type == 'notePage') {
		currentNote = page;
		$(pageNoN).val(page);
		$(pageNoDelete).val(page);
		$(pageNoAdd).val(page);
		div.innerHTML = '<object oncontextmenu="return false" style="height: 100%; width: 100%;" data="staticResources/pdfs/'
			+ file + '@' + page + '.pdf#toolbar=0"></object>';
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

function updateFile(fileId, sno, right, district, subDistrict) {

	if (right == 1 || right == 2)
		$
			.ajax({
				type: "POST",
				contentType: "application/json",
				url: "updateFileForVerify?sno=" + sno + "&district=" + district + "&subDistrict=" + subDistrict,
				dataType: 'json',
				success: function(response) {
					if (right == 1)
						document.getElementById('id02').style.display = 'block';
					$(sno1).val(response.department[0].sno);
					$(fileId1).val(response.department[0].fileId);
					$(volumeNo1).val(response.department[0].volumeNo);
					$(bookNo1).val(response.department[0].bookNo);
					$(documentNo1).val(response.department[0].documentNo);
					$(pageFrom1).val(response.department[0].pageFrom);
					$(pageTo1).val(response.department[0].pageTo);
					if (response.department[0].dateOfRegistration != null)
						$(dateOfRegistration1).val(response.department[0].dateOfRegistration.split('-').reverse().join('-'));
					$(documentType1).val(response.department[0].documentType);
					$(registrationDistrict1).val(response.department[0].registrationDistrict);
					$(srLocation1).val(response.department[0].srLocation);
					$(revenueDistrict1).val(response.department[0].revenueDistrict);

					$(marketValue1).val(response.department[0].marketValue);
					$(saleValue1).val(response.department[0].saleValue);
					$(stampDuty1).val(response.department[0].stampDuty);
					$(registrationFee1).val(response.department[0].registrationFee);

					$(tehsil1).val(response.department[0].tehsil);
					$(areaType1).val(response.department[0].areaType);
					$(villageName1).val(response.department[0].villageName);
					$(villageName1Hindi).val(response.department[0].villageNameHindi);
					$(wardName1).val(response.department[0].wardName);
					$(wardName1Hindi).val(response.department[0].wardNameHindi);
					$(areaName1).val(response.department[0].areaName);
					$(houseNo1).val(response.department[0].houseNo);
					$(halkaNo1).val(response.department[0].halkaNo);
					$(villageCode1).val(response.department[0].villageCode);
					$(khasraNo1).val(response.department[0].khasraNo);
					$(area1).val(response.department[0].area);
					$(areaUnit1).val(response.department[0].areaUnit);

					//update by ankush
					deleteTabaleExtraField();
					myCreateFunction(response.department[0], right);

					$(fileLocation1).val(response.department[0].location);
					$(district1).val(response.department[0].district);
					$(subDistrict1).val(response.department[0].subDistrict);
					$(status1).val(response.department[0].status);


					$(uploadDate1).val(response.department[0].uploadDate);
					$(verifiedBy1).val(response.department[0].verifiedBy);
					$(verifiedDate1).val(response.department[0].verifiedDate);
					$(comments1).val(response.department[0].comments);
					$(reasons1).val(response.department[0].reasons);
					$(totalPage1).val(response.department[0].totalPage);
					$(uploadedBy1).val(response.department[0].uploadedBy);



					//uncheck all check box
					var rejectCheckboxs = document.getElementsByName('rejectCheckbox');
					for (var i = 0; i < rejectCheckboxs.length; i++) {
						rejectCheckboxs[i].checked = false;
					}
				},
				error: function(error) {
					console.log(error);
					if (right != 2)
						setContent('You are not authorized to update files.');
				}

			});


}

function rejectFile() {
	var fileNum1 = document.forms["RejectForm"]["fileNum"].value;
	var userId1 = document.forms["RejectForm"]["userId"].value;
	var reasons1 = document.forms["RejectForm"]["reasons"].value;
	var comments1 = document.forms["RejectForm"]["comments"].value;
	var district = document.forms["RejectForm"]["district"].value;
	var type = document.forms["RejectForm"]["type"].value;

	document.getElementById("loaderReject").style.display = 'block';
document.getElementById("rejectButton").disabled = true;
	//for tracking
	const trackColumnsValue = [];
	/*const trackColumnNames = ['khasraNo', 'partyName1', 'relativeType1', 'relativeName1', 'panNo1', 'aadhar1', 'address1', 'partyName2', 'relativeType2', 'relativeName2', 'panNo2', 'aadhar2', 'address2'];*/
	const columnName = [];
	const columnId = [];


	if (reasons1 == '') {
		document.getElementById("loaderReject").style.display = 'none';
		document.getElementById("rejectButton").disabled = false;
		alert("Please select reason from dropdown.");
		return;
	}
	else if (comments1 == '') {
		document.getElementById("loaderReject").style.display = 'none';
		document.getElementById("rejectButton").disabled = false;
		alert("Please enter comments..");
		return;
	}

	else if (reasons1 == 'Data Entry Issue') {
		document.getElementById("loaderReject").style.display = 'none';
		document.getElementById("rejectButton").disabled = false;
		var rejectCheckboxs = document.getElementsByName('rejectCheckbox');

		for (var i = 0; i < rejectCheckboxs.length; i++) {
			if (rejectCheckboxs[i].checked) {
				var val = document.getElementById(rejectCheckboxs[i].value).value;

				///data for server
				columnId.push(rejectCheckboxs[i].value);//for js
				columnName.push(trackColumnNames[i]);//for district table

				val = val.replaceAll(',', ';');
				trackColumnsValue.push(val);//for track
			}
		}
		console.log(trackColumnsValue);
		if (trackColumnsValue.length == 0) {
			alert("check atleast one check box");
			return;
		}
	}


	$.ajax({
		type: "POST",
		url: "rejectFileForVerify",
		data: "fileNum=" + fileNum1 + "&comments=" + comments1 + "&reasons=" + reasons1
			+ "&userId=" + userId1 + "&type=" + type + "&district=" + district + "&trackColumnsValue=" + trackColumnsValue + "&columnName=" + columnName + "&columnId=" + columnId,
		success: function(response) {
			//console.log(response);
			document.getElementById("loaderReject").style.display = 'none';
			document.getElementById("rejectButton").disabled = false;
			document.getElementById("rejectFileSuccess").style.display = 'block';
			document.getElementById("RejectForm").reset();
			setTimeout(function() {
				document.location.reload()
			}, 2000);
			closeUpdateForm1();
		},

		error: function(error) {
			document.getElementById("loaderReject").style.display = 'none';
			document.getElementById("rejectFileError").style.display = 'block';
			document.getElementById("rejectButton").disabled = false;
			console.log(error);
		}

	});

}

/*Updated by :- kamal
Api Note:- Putting onchange function onTypeEnglish() for translatting Hindi to English Character 
Date:- 09/12/2021*/

var rowCount;
var rowCount1;
var rowCount2;
var count1;
var countParty2;
function myCreateFunction(partyValues, right) {
	var table;
	var tblBody;
	if (right == 2) {
		table = document.getElementById('updateMetaDataTable1');
		tblBody = document.getElementById('updateMetaDataTableTr1');
	}
	else {
		table = document.getElementById('updateMetaDataTable');
		tblBody = document.getElementById('updateMetaDataTableTr');
	}

	count1 = (partyValues.partyName1.match(/,/g) || []).length;

	trackColumnNames = ['khasraNo'];

	createParty1ColumnName(count1);


	for (var i = 0; i < count1 + 1; i++) {
		rowCount = table.rows.length;
		var tr = table.insertRow(rowCount - 1);

		var num;
		var addRowId;
		if (addRowId == undefined) {
			var num = Number(10) - 1;
			tr.id = num;
		}
		else {
			tr.id = addRowId;
			num = addRowId;
			addRowId = undefined;
		}

		var td1 = document.createElement('td');
		var td2 = document.createElement('td');
		var td3 = document.createElement('td');
		var td4 = document.createElement('td');

//byankush
var ids='';
		var partyType1 = partyValues.partyType1.split(',')[i] === undefined ? '' : partyValues.partyType1.split(',')[i];
		td1.innerHTML += '<label style="color:#567080;">Party Type:</label><br><input id=' + "partyType1_" + i + "" + ' name=' + "partyType1_" + i + "" + '  value=' + "'" + partyType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="partyTypes1" />';
		var partyName1 = partyValues.partyName1.split(',')[i] === undefined ? '' : partyValues.partyName1.split(',')[i];
		td2.innerHTML += '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName1_' + i + '" />  <br><input id=' + "partyName1_" + i + "" + ' name=' + "partyName1_" + i + "" + '   value=' + "'" + partyName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"  onchange="onTypeEnglish1_' + i + '(' + "partyName1_" + i + "" + ')" autocomplete="off" />';
		var partyName1Hindi = partyValues.partyName1Hindi.split(',')[i] === undefined ? '' : partyValues.partyName1Hindi.split(',')[i];
		ids="'partyName1Hindi_"+i+"'";
		td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input id=' + "partyName1Hindi_" + i + "" + ' name=' + "partyName1Hindi_" + i + "" + '   value=' + "'" + partyName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard('+ids+');"/>';
		
		var relativeType1 =getLastValueFromArray(partyValues.relativeType1.split(','),i);
		//var relativeType1 = partyValues.relativeType1.split(',')[i] === undefined ? '' : partyValues.relativeType1.split(',')[i];
		td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType1_' + i + '" />  <br><input id=' + "relativeType1_" + i + "" + ' name=' + "relativeType1_" + i + "" + '   value=' + "'" + relativeType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="relativeTypes1"/>';

		tr.appendChild(td1);
		tr.appendChild(td2);
		tr.appendChild(td3);
		tr.appendChild(td4);


		rowCount1 = table.rows.length;
		var tr1 = table.insertRow(rowCount1 - 1);

		var num1;
		var addRowId1;
		if (addRowId1 == undefined) {
			var num1 = Number(11) - 1;
			tr1.id = num1;
		}
		else {
			tr1.id = addRowId1;
			num1 = addRowId1;
			addRowId1 = undefined;
		}

		var td5 = document.createElement('td');
		var td6 = document.createElement('td');
		var td7 = document.createElement('td');
		var td8 = document.createElement('td');
		var td9 = document.createElement('td');

		var relativeName1 = getLastValueFromArray(partyValues.relativeName1.split(','), i);
		//var relativeName1 = partyValues.relativeName1.split(',')[i] === undefined ? '' : partyValues.relativeName1.split(',')[i];

		td5.innerHTML += '<label style="color:#567080;">Relative Name:  <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName1_' + i + '" /></label> <br><input id=' + "relativeName1_" + i + "" + ' name=' + "relativeName1_" + i + "" + '  value=' + "'" + relativeName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"	onchange="onTypeEnglish11_' + i + '(this)" autocomplete="off"  />';
		var relativeName1Hindi = getLastValueFromArray(partyValues.relativeName1Hindi.split(','), i);
		//var relativeName1Hindi = partyValues.relativeName1Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName1Hindi.split(',')[i];
		ids = "'relativeName1Hindi_" + i + "'";
		td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input id=' + "relativeName1Hindi_" + i + "" + ' name=' + "relativeName1Hindi_" + i + "" + '   value=' + "'" + relativeName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"  onkeypress="virtualKeyboard(' + ids + ');"/><label style="color:#567080;">Same Relative Name In Next</label><input type="checkbox" name="sameRelativeName" id=' + "relativeName1Same_" + i + "" + ' onclick="relativeNameSame();">';


		//panNo logic
		var panNo1 = partyValues.panNo1.split(',')[i] === undefined ? '' : partyValues.panNo1.split(',')[i];

		var pan1 = "";
		var adhaar1 = "";
		var regex = /([A-Z]){5}([0-9]){4}([A-Z]){1}$/;
		if (regex.test(panNo1.toUpperCase()))
			pan1 = panNo1;
		else
			adhaar1 = panNo1;


		//
		pan1 = pan1.replace("@", "NA");
		adhaar1 = adhaar1.replace("@", "NA");
		td7.innerHTML += '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo1_' + i + '" /><br><input id=' + "panNo1_" + i + "" + ' name=' + "panNo1_" + i + "" + '   value=' + "'" + pan1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="adhaarNo1_' + i + '" /><br><input id=' + "adhaarNo1_" + i + "" + ' name=' + "adhaarNo1_" + i + "" + '   value=' + "'" + adhaar1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var sex1 =getLastValueFromArray(partyValues.sex1.split(','),i);
		//var sex1 = partyValues.sex1.split(',')[i] === undefined ? '' : partyValues.sex1.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex1_" + i + "" + ' name=' + "sex1_" + i + "" + '   value=' + "'" + sex1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="sex11"/>';

		tr1.appendChild(td5);

		tr1.appendChild(td6);
		tr1.appendChild(td7);
		tr1.appendChild(td8);


		rowCount2 = table.rows.length;
		var tr2 = table.insertRow(rowCount2 - 1);

		var num2;
		var addRowId2;
		if (addRowId2 == undefined) {
			var num2 = Number(12) - 1;
			tr2.id = num2;
		}
		else {
			tr2.id = addRowId2;
			num2 = addRowId2;
			addRowId2 = undefined;
		}

        document.createElement('table')




		var td9 = document.createElement('td');
		var td10 = document.createElement('td');
		var td11 = document.createElement('td');
		var td12 = document.createElement('td');

		var sex1 =getLastValueFromArray(partyValues.sex1.split(','),i);
		//var sex1 = partyValues.sex1.split(',')[i] === undefined ? '' : partyValues.sex1.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex1_" + i + "" + ' name=' + "sex1_" + i + "" + '   value=' + "'" + sex1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="sex11"/>';

		var caste1 = getLastValueFromArray(partyValues.caste1.split(','), i);
		//var caste1 = partyValues.caste1.split(',')[i] === undefined ? '' : partyValues.caste1.split(',')[i];
		td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input id=' + "caste1_" + i + "" + ' name=' + "caste1_" + i + "" + '   value=' + "'" + caste1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="Castes1"/><label style="color:#567080;">Same Caste In Next</label><br><input type="checkbox" name="casteAddress" id=' + "caste1Same_" + i + "" + ' onclick="casteSame();">';


		var address1 = getLastValueFromArray(partyValues.address1.split(','), i);
		//var address1 = partyValues.address1.split(',')[i] === undefined ? '' : partyValues.address1.split(',')[i];

		td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address1_' + i + '" /><br><textarea id=' + "address1_" + i + "" + ' name=' + "address1_" + i + "" + '   value=' + "'" + address1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true" rows="4"  autocomplete="off" >' + address1 + '</textarea><label style="color:#567080;">Same Address In Next</label><input type="checkbox" name="sameAddress" id=' + "address1Same_" + i + "" + ' onclick="addressSame();">';  /* onchange="onTypeEnglish111_' + i + '(this)"*/
		var address1Hindi = partyValues.address1Hindi.split(',')[i] === undefined ? '' : partyValues.address1Hindi.split(',')[i];
		ids = "'address1Hindi_" + i + "'";
		td12.innerHTML += '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address1Hindi_" + i + "" + ' name=' + "address1Hindi_" + i + "" + '   value=' + "'" + address1Hindi + "'" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif ; display:none;" required="true" rows="4"  onkeypress="virtualKeyboard(' + ids + ');">' + address1Hindi + '</textarea>';


		tr2.appendChild(td9);
		tr2.appendChild(td10);
		tr2.appendChild(td11);
		tr2.appendChild(td12);
		pan1 = "";
		adhaar1 = "";


	}

	if (count1 > 0) {
		var addressCount = (partyValues.address1.match(/,/g) || []).length;
		if (addressCount == 0) {
			for (var i = 1; i < count1 + 1; i++) {
				document.getElementById('address1_' + i).value = partyValues.address1;
			}

		}

	}
	if (count1 > 0) {
		var relativeCount = (partyValues.relativeName1.match(/,/g) || []).length;
		if (relativeCount == 0) {
			for (var i = 1; i < count1 + 1; i++) {
				document.getElementById('relativeName1_' + i).value = partyValues.relativeName1;
			}

		}

	}
	if (count1 > 0) {
		var casteCount = (partyValues.caste1.match(/,/g) || []).length;
		if (casteCount == 0) {
			for (var i = 1; i < count1 + 1; i++) {
				document.getElementById('caste1_' + i).value = partyValues.caste1;
			}

		}

	}
	if (count1 > 0) {
		var relativeHindiCount = (partyValues.relativeName1Hindi.match(/,/g) || []).length;
		if (relativeHindiCount == 0) {
			for (var i = 1; i < count1 + 1; i++) {
				document.getElementById('relativeName1Hindi_' + i).value = partyValues.relativeName1Hindi;
			}

		}

	}
	
    
    /*  while(i<50)
      {
        var row = table.insertRow(rowCount2);
		row.setAttribute("id", countparty+"addparty1");
		row.setAttribute("style", "hight:35px,width:125px")
        countparty++;
        var row1 = table.insertRow(rowCount2+1);
		row1.setAttribute("id",countparty+"addparty1");
		row1.setAttribute("style", "hight:35px,width:125px")
        countparty++;
        var row2 = table.insertRow(rowCount2+2);
		row2.setAttribute("id", countparty+"addparty1");
		row2.setAttribute("style", "hight:35px,width:125px")
		countparty++;
		i++;
     }  */
     
     
     
	var rowCount5 = table.rows.length;
	var tr13 = table.insertRow(rowCount5 - 1);
	tr13.id="updateMetaDataTableTr2";
	var td13 = document.createElement('td');
	td13.innerHTML += '<b>Party 2 Details:</b> <span  class="btn btn-success" id="addParty1" onclick="addNewParty1()"> <i class="fa fa-user-plus"  aria-hidden="true"></i></span ><br>';
				   
	td13.id = "partyType2";
	tr13.appendChild(td13);

	countParty2 = (partyValues.partyName2.match(/,/g) || []).length;
	createParty2ColumnName(countParty2);

	var j = 0;
	for (var i = 0; i < countParty2 + 1; i++) {
		var rowCount4 = table.rows.length;
		var tr = table.insertRow(rowCount4 - 1);

		var num;
		var addRowId;
		if (addRowId == undefined) {
			var num = Number(10) - 1;
			tr.id = num;
		}
		else {
			tr.id = addRowId;
			num = addRowId;
			addRowId = undefined;
		}

		var td1 = document.createElement('td');
		var td2 = document.createElement('td');
		var td3 = document.createElement('td');
		var td4 = document.createElement('td');

		var partyType2 = partyValues.partyType2.split(',')[i] === undefined ? '' : partyValues.partyType2.split(',')[i];
		td1.innerHTML += '<label style="color:#567080;">Party Type:</label><br><input id=' + "partyType2_" + i + "" + ' name=' + "partyType2_" + i + "" + '   value=' + "'" + partyType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="partyTypes1"/>';
		var partyName2 = partyValues.partyName2.split(',')[i] === undefined ? '' : partyValues.partyName2.split(',')[i];
		td2.innerHTML += '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName2_' + i + '" /><br><input id=' + "partyName2_" + i + "" + ' name=' + "partyName2_" + i + "" + '   value=' + "'" + partyName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onchange="onTypeEnglish2_' + i + '(this)" autocomplete="off"  />';
		var partyName2Hindi = partyValues.partyName2Hindi.split(',')[i] === undefined ? '' : partyValues.partyName2Hindi.split(',')[i];
		ids="'partyName2Hindi_"+i+"'";
		td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input id=' + "partyName2Hindi_" + i + "" + ' name=' + "partyName2Hindi_" + i + "" + '   value=' + "'" + partyName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard('+ids+');"/>';
		
		var relativeType2 =getLastValueFromArray(partyValues.relativeType2.split(','),i);
		//var relativeType2 = partyValues.relativeType2.split(',')[i] === undefined ? '' : partyValues.relativeType2.split(',')[i];
		td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType2_' + i + '" /><br><input id=' + "relativeType2_" + i + "" + ' name=' + "relativeType2_" + i + "" + '   value=' + "'" + relativeType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="relativeTypes1"/><label style="color:#567080;">Same Relative Name In Next</label><input type="checkbox" name="sameRelativeName" id=' + "relativeType2Same_" + i + "" + ' onclick="relativeTypeSame2();">';

		tr.appendChild(td1);

		tr.appendChild(td2);
		tr.appendChild(td3);
		tr.appendChild(td4);


		rowCount1 = table.rows.length;
		var tr1 = table.insertRow(rowCount1 - 1);

		var num1;
		var addRowId1;
		if (addRowId1 == undefined) {
			var num1 = Number(11) - 1;
			tr1.id = num1;
		}
		else {
			tr1.id = addRowId1;
			num1 = addRowId1;
			addRowId1 = undefined;
		}

		var td5 = document.createElement('td');
		var td6 = document.createElement('td');
		var td7 = document.createElement('td');
		var td8 = document.createElement('td');


		//panNo logic
		var panNo2 = partyValues.panNo2.split(',')[i] === undefined ? '' : partyValues.panNo2.split(',')[i];
		var pan2 = "";
		var adhaar2 = "";
		var regex = /([A-Z]){5}([0-9]){4}([A-Z]){1}$/;
		if (regex.test(panNo2.toUpperCase()))
			pan2 = panNo2;
		else
			adhaar2 = panNo2;


		var relativeName2 = getLastValueFromArray(partyValues.relativeName2.split(','), i);
		//var relativeName2 = partyValues.relativeName2.split(',')[i] === undefined ? '' : partyValues.relativeName2.split(',')[i];
		td5.innerHTML += '<label style="color:#567080;">Relative Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName2_' + i + '" /><br><input id=' + "relativeName2_" + i + "" + ' name=' + "relativeName2_" + i + "" + '   value=' + "'" + relativeName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onchange="onTypeEnglish22_' + i + '(this)" autocomplete="off"/>';
		var relativeName2Hindi = getLastValueFromArray(partyValues.relativeName2Hindi.split(','), i);
		//var relativeName2Hindi = partyValues.relativeName2Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName2Hindi.split(',')[i];
		ids = "'relativeName2Hindi_" + i + "'";
		td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input id=' + "relativeName2Hindi_" + i + "" + ' name=' + "relativeName2Hindi_" + i + "" + '   value=' + "'" + relativeName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard(' + ids + ');"/><label style="color:#567080;">Same Relative Name In Next</label><input type="checkbox" name="sameRelativeName2" id=' + "relativeName2Same_" + i + "" + ' onclick="relativeNameSame2();">';
		pan2 = pan2.replace("@", "NA");
		adhaar2 = adhaar2.replace("@", "NA");
		td7.innerHTML += '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo2_' + i + '" /><br><input id=' + "panNo2_" + i + "" + ' name=' + "panNo2_" + i + "" + '   value=' + "'" + pan2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		
		var sex2 =getLastValueFromArray(partyValues.sex2.split(','),i);
		//var sex2 = partyValues.sex2.split(',')[i] === undefined ? '' : partyValues.sex2.split(',')[i];
		td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="adhaar2_' + i + '" /><br><input id=' + "adhaar2_" + i + "" + ' name=' + "adhaar2_" + i + "" + '   value=' + "'" + adhaar2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';


		tr1.appendChild(td5);
		tr1.appendChild(td6);
		tr1.appendChild(td7);
		tr1.appendChild(td8);


		rowCount2 = table.rows.length;
		var tr2 = table.insertRow(rowCount2 - 1);

		var num2;
		var addRowId2;
		if (addRowId2 == undefined) {
			var num2 = Number(12) - 1;
			tr2.id = num2;
		}
		else {
			tr2.id = addRowId2;
			num2 = addRowId2;
			addRowId2 = undefined;
		}

		var td9 = document.createElement('td');
		var td10 = document.createElement('td');
		var td11 = document.createElement('td');
		var td12 = document.createElement('td');

		var sex2 =getLastValueFromArray(partyValues.sex2.split(','),i);
		//var sex2 = partyValues.sex2.split(',')[i] === undefined ? '' : partyValues.sex2.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex2_" + i + "" + ' name=' + "sex2_" + i + "" + '   value=' + "'" + sex2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="sex11"/>';
		var caste2 = getLastValueFromArray(partyValues.caste2.split(','), i);
		//var caste2 = partyValues.caste2.split(',')[i] === undefined ? '' : partyValues.caste2.split(',')[i];
		td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input id=' + "caste2_" + i + "" + ' name=' + "caste2_" + i + "" + '   value=' + "'" + caste2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="Castes1"/><label style="color:#567080;">Same Caste In Next</label><br><input type="checkbox" name="casteAddress" id=' + "caste2Same_" + i + "" + ' onclick="casteSame2();">';

		//update by ankush on 25-04-2022
		var address2 = getLastValueFromArray(partyValues.address2.split(','), i);
		//var address2 = partyValues.address2.split(',')[i] === undefined ? '' : partyValues.address2.split(',')[i];
		td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address2_' + i + '" /><br><textarea id=' + "address2_" + i + "" + ' name=' + "address2_" + i + "" + '   value=' + "'" + address2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true" rows="4"   autocomplete="off"   >' + address2 + '</textarea><label style="color:#567080;">Same Address In Next</label><br><input type="checkbox" name="sameAddress" id=' + "address2Same_" + i + "" + ' onclick="addressSame2();">';   /*onchange="onTypeEnglish222_' + i + '(this)"*/
		var address2Hindi = partyValues.address2Hindi.split(',')[i] === undefined ? '' : partyValues.address2Hindi.split(',')[i];
		ids = "'address2Hindi_" + i + "'";
		td12.innerHTML += '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address2Hindi_" + i + "" + ' name=' + "address2Hindi_" + i + "" + '   value=' + "'" + address2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif; display:none" required="true" rows="4"  onkeypress="virtualKeyboard(' + ids + ');">' + address2Hindi + '</textarea>';

		tr2.appendChild(td9);
		tr2.appendChild(td10);
		tr2.appendChild(td11);
		tr2.appendChild(td12);

		adhaar2 = "";
		pan2 = "";
	}
	
	if (countParty2 > 0) {
		var address2Count=(partyValues.address2.match(/,/g) || []).length;
		if(address2Count==0)
		{
			for (var i = 1; i < countParty2 + 1; i++) 
			{
				document.getElementById('address2_'+i).value=partyValues.address2;
			}
			
		}

	}
	if (countParty2 > 0) {
		var relative2Count=(partyValues.relativeName2.match(/,/g) || []).length;
		if(relative2Count==0)
		{
			for (var i = 1; i < countParty2 + 1; i++) 
			{
				document.getElementById('relativeName2_'+i).value=partyValues.relativeName2;
			}
			
		}

	}
	if (countParty2 > 0) {
		var casteCount=(partyValues.caste2.match(/,/g) || []).length;
		if(casteCount==0)
		{
			for (var i = 1; i < countParty2 + 1; i++) 
			{
				document.getElementById('caste2_'+i).value=partyValues.caste2;
			}
			
		}

	}
	if (countParty2 > 0) {
		var relativeHindiCount=(partyValues.relativeName2Hindi.match(/,/g) || []).length;
		if(relativeHindiCount==0)
		{
			for (var i = 1; i < countParty2 + 1; i++) 
			{
				document.getElementById('relativeName2Hindi_'+i).value=partyValues.relativeName2Hindi;
			}
			
		}

	}
	
	
	/* while(i<50)
      {
        var row2_0 = table.insertRow(rowCount2);
		row2_0.setAttribute("id", countparty2+"addparty2");
		row2_0.setAttribute("style", "hight:35px,width:125px")
        countparty2++;
        var row2_1 = table.insertRow(rowCount2 + 1);
		row2_1.setAttribute("id",countparty2+"addparty2");
		row2_1.setAttribute("style", "hight:35px,width:125px")
        countparty2++;
        var row2_2 = table.insertRow(rowCount2 + 2);
		row2_2.setAttribute("id", countparty2+"addparty2");
		row2_2.setAttribute("style", "hight:35px,width:125px")
		countparty2++;
		i++;
     }  */
     
	   
}

function applyDeletePage() {

	var autoFileId = document.getElementById('autoPPONo').value;
	var pageNoDelete = document.getElementById('pageNoDelete').value;
	var typeDelete = document.getElementById('typeDelete').value;
	var districtDelete = document.getElementById('districtDelete').value;
	var sno = document.getElementById("sno1");
	document.getElementById("loaderDelete").style.display = 'block';

	$
		.ajax({
			type: "POST",
			dataType: 'text',
			url: 'deletePageForVerify?district='
				+ districtDelete + '&type='
				+ typeDelete + '&fileId=' + autoFileId
				+ '&pageNo=' + pageNoDelete
			,
			cache: false,
			success: function(response) {
				console.log(response);
				document.getElementById("loaderDelete").style.display = 'none';
				document.getElementById("id01").innerHTML = document.getElementById("id01").innerHTML;
				viewFileForVerify(autoFileId, sno.value, 1, "subDistrict", districtDelete, typeDelete)

				//Success validation  and form reset
				document.getElementById("deletePageSuccess").style.display = 'block';
				document.getElementById("deletePageForms").reset();

			},

			error: function(error) {
				//error validation 
				document.getElementById("loaderDelete").style.display = 'none';
				document.getElementById("deletePageError").style.display = 'block';

			}

		});


}

function addPageSubmit() {

	var fileNo1 = document.getElementById("autoPPONo1");
	var sno = document.getElementById("sno1");
	var district = document.getElementById("districtDEL").value;
	var subdistrict = document.getElementById("type");
	document.getElementById("loaderAdd").style.display = 'block';
	// Get form
	var form = $('#addPageForms')[0];

	var data = new FormData(form);

	$.ajax({
		type: "POST",
		enctype: 'multipart/form-data',
		url: "addPageForVerify",
		data: data,
		//http://api.jquery.com/jQuery.ajax/
		//https://developer.mozilla.org/en-US/docs/Web/API/FormData/Using_FormData_Objects
		processData: false, //prevent jQuery from automatically transforming the data into a query string
		contentType: false,
		cache: false,
		timeout: 600000,
		success: function(response) {
			console.log(response);
			document.getElementById("loaderAdd").style.display = 'none';
			document.getElementById("id01").innerHTML = document.getElementById("id01").innerHTML;
			viewFileForVerify(fileNo1.value, sno.value, 1, "subDistrict", district, subdistrict.value)

			//Success validation  and form reset
			if (response != 'false')
				document.getElementById("addPageSuccess").style.display = 'block';
			else
				document.getElementById("addPageSuccess2").style.display = 'block';
			document.getElementById("addPageForms").reset();

		},
		error: function(e) {
			//error validation 
			document.getElementById("loaderAdd").style.display = 'none';
			document.getElementById("addPageError").style.display = 'block';
		}
	});

}

function approveFile() {
	var fileNumA = document.forms["ApproveForm"]["fileNumA"].value;
	var userIdA = document.forms["ApproveForm"]["userId"].value;
	var district = document.forms["ApproveForm"]["district"].value;
	var type = document.forms["ApproveForm"]["type"].value;
	document.getElementById("loaderApprove").style.display = 'block';

	$.ajax({
		type: "POST",
		url: "approveFileForVerify",
		data: "fileNum=" + fileNumA + "&userId=" + userIdA + "&district=" + district + "&type=" + type,
		success: function(response) {
			document.getElementById("loaderApprove").style.display = 'none';
			document.getElementById("approveFileSuccess").style.display = 'block';
			document.getElementById("ApproveForm").reset();
			setTimeout(function() {
				document.location.reload()
			}, 1000);
			closeUpdateForm1();
		},

		error: function(error) {
			document.getElementById("loaderApprove").style.display = 'none';
			document.getElementById("approveFileError").style.display = 'block';

		}

	});
}

function updateMetaData1() {
	document.getElementById('loaderG').style.display = 'block';

	var fileId = document.getElementById('fileId1').value;
	var volumeNo = document.getElementById('volumeNo1').value;
	var bookNo = document.getElementById('bookNo1').value;
	var documentNo = document.getElementById('documentNo1').value;
	var pageFrom = document.getElementById('pageFrom1').value;
	var pageTo = document.getElementById('pageTo1').value;
	var dateOfRegistration = document.getElementById('dateOfRegistration1').value;
	var documentType = document.getElementById('documentType1').value;
	var registrationDistrict = document.getElementById('registrationDistrict1').value;
	var srLocation = document.getElementById('srLocation1').value;
	var revenueDistrict = document.getElementById('revenueDistrict1').value;
	var marketValue = document.getElementById('marketValue1').value;
	var saleValue = document.getElementById('saleValue1').value;
	var stampDuty = document.getElementById('stampDuty1').value;
	var registrationFee = document.getElementById('registrationFee1').value;
	var tehsil = document.getElementById('tehsil1').value;
	var areaType = document.getElementById('areaType1').value;
	var villageName = document.getElementById('villageName1').value;
	var wardName = document.getElementById('wardName1').value;
	var wardNameHindi = document.getElementById('wardName1Hindi').value;
	var villageNameHindi = document.getElementById('villageName1Hindi').value;
	var areaName = document.getElementById('areaName1').value;
	var houseNo = document.getElementById('houseNo1').value;
	var halkaNo = document.getElementById('halkaNo1').value;
	var villageCode = document.getElementById('villageCode1').value;
	var khasraNo = document.getElementById('khasraNo1').value;
	var area = document.getElementById('area1').value;
	var areaUnit = document.getElementById('areaUnit1').value;


    //If sub party contains same details
    
    


	//Merge the column
	var partyName1new;
	
	var newParty1Count = 0;
    var newParty2Count = 0;

	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("partyName1_" + i + "").value;
		partyName1new = partyName1new + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addPartyName1_" + i + "").value;
			
			//condition add by ankush for log's on 10-03-2022
			if (!(addparty_Name === 'undefined' || addparty_Name === '')) {
				newParty1Count++;
			}

			partyName1new = partyName1new + "," + addparty_Name;
		}
		partyName1new=removeExtraComma(partyName1new);
	}
	var partyName1 = partyName1new.replace("undefined,", "");
	if (partyName1.lastIndexOf(",") === (partyName1.length - 1)) {
		partyName1 = partyName1.slice(0, -1);
	}

	var partyName2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("partyName2_" + i + "").value;
		
		
		
		partyName2new = partyName2new + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addPartyName2_" + i + "").value;
			
			//condition add by ankush for log's on 10-03-2022
if (!(addparty_Name === 'undefined' || addparty_Name === '')) {
newParty2Count++;
}
			
			partyName2new = partyName2new + "," + addparty_Name;
		}
		partyName2new=removeExtraComma(partyName2new);
		
	}
	var partyName2 = partyName2new.replace("undefined,", "");
	if (partyName2.lastIndexOf(",") === (partyName2.length - 1)) {
		partyName2 = partyName2.slice(0, -1);
	}


	var partyName1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("partyName1Hindi_" + i + "").value;
		partyName1Hindinew = partyName1Hindinew + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addPartyNameHindi1_" + i + "").value;
			partyName1Hindinew = partyName1Hindinew + "," + addparty_Name;
		}
		partyName1Hindinew=removeExtraComma(partyName1Hindinew);
	}
	partyName1Hindi = partyName1Hindinew.replace("undefined,", "");
	if (partyName1Hindi.lastIndexOf(",") === (partyName1Hindi.length - 1)) {
		partyName1Hindi = partyName1Hindi.slice(0, -1);
	}


	var partyName2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("partyName2Hindi_" + i + "").value;
		partyName2Hindinew = partyName2Hindinew + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addPartyNameHindi2_" + i + "").value;
			partyName2Hindinew = partyName2Hindinew + "," + addparty_Name;
		}
		partyName2Hindinew=removeExtraComma(partyName2Hindinew);
	}
	var partyName2Hindi = partyName2Hindinew.replace("undefined,", "");
	if (partyName2Hindi.lastIndexOf(",") === (partyName2Hindi.length - 1)) {
		partyName2Hindi = partyName2Hindi.slice(0, -1);
	}


	var partyType1 = document.getElementById("partyType1_0").value;
	var partyType2 = document.getElementById("partyType2_0").value;

	var panNo1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("panNo1_" + i + "").value;
		var adhaar_No = document.getElementById("adhaarNo1_" + i + "").value;
		if(party_Name=='')
		party_Name='NA';
		if(adhaar_No=='')
		adhaar_No='NA';
		panNo1new = panNo1new + party_Name + "," + adhaar_No + ";";

	}
	if (count != 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addPanNo1_" + i + "").value;
			var adhaar_No = document.getElementById("addAdhaarNo1_" + i + "").value;
			if(addparty_Name=='')
		addparty_Name='NA';
		if(adhaar_No=='')
		adhaar_No='NA';
			panNo1new = panNo1new + addparty_Name + "," + adhaar_No + ";";
		}
		panNo1new = removeExtraComma(panNo1new);
	}
	//Removing extra commoa in pan number one in party one 
	var panNo1 = removeExtraComma(panNo1new);

	var panNo2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("panNo2_" + i + "").value;
		var adhaar_No1 = document.getElementById("adhaar2_" + i + "").value;
		if(party_Name=='')
		party_Name='NA';
		if(adhaar_No1=='')
		adhaar_No1='NA';
		panNo2new = panNo2new + party_Name + "," + adhaar_No1 + ";";

	}
	if (count2 != 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addPanNo2_" + i + "").value;
			var adhaar_No = document.getElementById("addAdhaarNo2_" + i + "").value;
			if(addparty_Name=='')
		addparty_Name='NA';
		if(adhaar_No=='')
		adhaar_No='NA';
			panNo2new = panNo2new + addparty_Name + "," + adhaar_No + ";";

		}
		panNo2new=removeExtraComma(panNo2new);
	}
	//Removing Extra commoa in pan two in party two
	var panNo2 = removeExtraComma(panNo2new);

	var sex1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("sex1_" + i + "").value;
		sex1new = sex1new + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addSex1_" + i + "").value;
			sex1new = sex1new + "," + addparty_Name;
		}
		sex1new=removeExtraComma(sex1new);
	}
	var sex1 = sex1new.replace("undefined,", "");
	if (sex1.lastIndexOf(",") === (sex1.length - 1)) {
		sex1 = sex1.slice(0, -1);
	}
	if (sex1.indexOf(",") === 0) {
		sex1 = sex1.substring(1);
	}

	var sex2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("sex2_" + i + "").value;
		sex2new = sex2new + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addSex2_" + i + "").value;
			sex2new = sex2new + "," + addparty_Name;
		}
		sex2new=removeExtraComma(sex2new);
	}
	var sex2 = sex2new.replace("undefined,", "");
	if (sex2.lastIndexOf(",") === (sex2.length - 1)) {
		sex2 = sex2.slice(0, -1);
	}
	if (sex2.indexOf(",") === 0) {
		sex2 = sex2.substring(1);
	}

	var caste1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("caste1_" + i + "").value;
		caste1new = caste1new + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addCaste1_" + i + "").value;
			caste1new = caste1new + "," + addparty_Name;
		}
		caste1new=removeExtraComma(caste1new);
	}
	var caste1 = caste1new.replace("undefined,", "");
	if (caste1.lastIndexOf(",") === (caste1.length - 1)) {
		caste1 = caste1.slice(0, -1);
	}


	var caste2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("caste2_" + i + "").value;
		caste2new = caste2new + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addCaste2_" + i + "").value;
			caste2new = caste2new + "," + addparty_Name;
		}
		caste2new=removeExtraComma(caste2new);
	}
	var caste2 = caste2new.replace("undefined,", "");
	if (caste2.lastIndexOf(",") === (caste2.length - 1)) {
		caste2 = caste2.slice(0, -1);
	}


	var relativeType1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("relativeType1_" + i + "").value;
		relativeType1new = relativeType1new + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addRelativeType1_" + i + "").value;
			relativeType1new = relativeType1new + "," + addparty_Name;
		}
		relativeType1new=removeExtraComma(relativeType1new);
	}
	var relativeType1 = relativeType1new.replace("undefined,", "");
	if (relativeType1.lastIndexOf(",") === (relativeType1.length - 1)) {
		relativeType1 = relativeType1.slice(0, -1);
	}


	var relativeName1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("relativeName1_" + i + "").value;
		relativeName1new = relativeName1new + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addRelativeName1_" + i + "").value;
			relativeName1new = relativeName1new + "," + addparty_Name;
		}
		relativeName1new=removeExtraComma(relativeName1new);
	}
	var relativeName1 = relativeName1new.replace("undefined,", "");
	if (relativeName1.lastIndexOf(",") === (relativeName1.length - 1)) {
		relativeName1 = relativeName1.slice(0, -1);
	}


	var relativeName1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name =document.getElementById("relativeName1Hindi_" + i + "").value;
		relativeName1Hindinew = relativeName1Hindinew + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addRelativeNameHindi1_" + i + "").value;
			relativeName1Hindinew = relativeName1Hindinew + "," + addparty_Name;
		}
		relativeName1Hindinew=removeExtraComma(relativeName1Hindinew);
	}
	var relativeName1Hindi = relativeName1Hindinew.replace("undefined,", "");
	if (relativeName1Hindi.lastIndexOf(",") === (relativeName1Hindi.length - 1)) {
		relativeName1Hindi = relativeName1Hindi.slice(0, -1);
	}


	var relativeType2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("relativeType2_" + i + "").value;
		relativeType2new = relativeType2new + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addRelativeType2_" + i + "").value;
			relativeType2new = relativeType2new + "," + addparty_Name;
		}
		relativeType2new=removeExtraComma(relativeType2new);
	}
	var relativeType2 = relativeType2new.replace("undefined,", "");
	if (relativeType2.lastIndexOf(",") === (relativeType2.length - 1)) {
		relativeType2 = relativeType2.slice(0, -1);
	}


	var relativeName2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("relativeName2_" + i + "").value;
		relativeName2new = relativeName2new + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addRelativeName2_" + i + "").value;
			relativeName2new = relativeName2new + "," + addparty_Name;
		}
		relativeName2new=removeExtraComma(relativeName2new);
	}
	var relativeName2 = relativeName2new.replace("undefined,", "");
	if (relativeName2.lastIndexOf(",") === (relativeName2.length - 1)) {
		relativeName2 = relativeName2.slice(0, -1);
	}


	var relativeName2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("relativeName2Hindi_" + i + "").value;
		relativeName2Hindinew = relativeName2Hindinew + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name = document.getElementById("addRelativeNameHindi2_" + i + "").value;
			relativeName2Hindinew = relativeName2Hindinew + "," + addparty_Name;
		}
		relativeName2Hindinew=removeExtraComma(relativeName2Hindinew);
	}
	var relativeName2Hindi = relativeName2Hindinew.replace("undefined,", "");
	if (relativeName2Hindi.lastIndexOf(",") === (relativeName2Hindi.length - 1)) {
		relativeName2Hindi = relativeName2Hindi.slice(0, -1);
	}


	var address1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("address1_" + i + "").value;
		address1new = address1new + "," + party_Name;
	}
	if (count!= 0) {
		for (var i = 0; i < count; i++) {
			var addparty_Name = document.getElementById("addAddress1_" + i + "").value;
			address1new = address1new + "," + addparty_Name;
		}
		address1new=removeExtraComma(address1new);
	}
	var address1 = address1new.replace("undefined,", "");
	if (address1.lastIndexOf(",") === (address1.length - 1)) {
		address1 = address1.slice(0, -1);
	}


	var address2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("address2_" + i + "").value;
		address2new = address2new + "," + party_Name;
	}
	if (count2!= 0) {
		for (var i = 0; i < count2; i++) {
			var addparty_Name =document.getElementById("addAddress2_" + i + "").value;
			address2new = address2new + "," + addparty_Name;
		}
		address2new=removeExtraComma(address2new);
	}
	var address2 = address2new.replace("undefined,", "");
	if (address2.lastIndexOf(",") === (address2.length - 1)) {
		address2 = address2.slice(0, -1);
	}


	var address1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.getElementById("address1Hindi_" + i + "").value;
		address1Hindinew = address1Hindinew + "," + party_Name;
	}
	var address1Hindi = address1Hindinew.replace("undefined,", "");
	if (address1Hindi.lastIndexOf(",") === (address1Hindi.length - 1)) {
		address1Hindi = address1Hindi.slice(0, -1);
	}


	var address2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.getElementById("address2Hindi_" + i + "").value;
		address2Hindinew = address2Hindinew + "," + party_Name;
	}
	var address2Hindi = address2Hindinew.replace("undefined,", "");
	if (address2Hindi.lastIndexOf(",") === (address2Hindi.length - 1)) {
		address2Hindi = address2Hindi.slice(0, -1);
	}


	//for party1 if its subParty contains similar details  

	//comment this code by ankush
	/*if (caste1new.includes(",")) {
		const myArray = caste1new.split(",");
		if (myArray[1] === myArray[2]) {
			caste1 = myArray[1];
		}
	}
	if (relativeName1new.includes(",")) {
		const myArray = relativeName1new.split(",");
		if (myArray[1] === myArray[2]) {
			relativeName1 = myArray[1];
		}
	}
	if (address1new.includes(",")) {
		const myArray = address1new.split(",");
		if (myArray[1] === myArray[2]) {
			address1 = myArray[1];
		}
	}
	if (relativeName1Hindinew.includes(",")) {
		const myArray = relativeName1Hindinew.split(",");
		if (myArray[1] === myArray[2]) {
			relativeName1Hindi = myArray[1];
		}
	}


//for party2 if its subParty contains similar details 
    
	if (caste2new.includes(",")) {
		const myArray = caste2new.split(",");
		if (myArray[1] === myArray[2]) {
			caste2 = myArray[1];
		}
	}
	if (relativeName2new.includes(",")) {
		const myArray = relativeName2new.split(",");
		if (myArray[1] === myArray[2]) {
			relativeName2 = myArray[1];
		}
	}
	if (address2new.includes(",")) {
		const myArray = address2new.split(",");
		if (myArray[1] === myArray[2]) {
			address2 = myArray[1];
		}
	}
	if (relativeName2Hindinew.includes(",")) {
		const myArray = relativeName2Hindinew.split(",");
		if (myArray[1] === myArray[2]) {
			relativeName2Hindi = myArray[1];
		}
	}*/



	var district = document.getElementById("district1").value;
	var subDistrict = document.getElementById("subDistrict1").value;
	var location = document.getElementById("fileLocation1").value;
	var sno = document.getElementById("sno1").value;
	var status = document.getElementById("status1").value;
	var uploadDate = document.getElementById("uploadDate1").value;
	var verifiedBy = document.getElementById("verifiedBy1").value;
	var verifiedDate = document.getElementById("verifiedDate1").value;
	var comments = document.getElementById("comments1").value;
	var reasons = document.getElementById("reasons1").value;
	var totalPage = document.getElementById("totalPage1").value;
	var uploadedBy = document.getElementById("uploadedBy1").value;


	//by ankush
	panNo1 = panNo1.replace("undefined", "");
	panNo2 = panNo2.replace("undefined", "");
	//pan card validation

	var tempPanNoArray = panNo1.split(";");
	var newTempPan = "";
	var party1Size = partyName1.split(",").length;
	for (var i = 0; i < party1Size; i++) {
		var temp = tempPanNoArray[i].split(",");
		if (temp[0] != '' && temp[0] != 'NA') {
			newTempPan = newTempPan + temp[0] + ",";
		} else if (temp[1] != '' && temp[1] != 'NA') {
			newTempPan = newTempPan + temp[1] + ",";
		}
		else
			newTempPan = newTempPan + "NA,";
	}
	newTempPan = newTempPan.replace("undefined", "");
	panNo1 = removeExtraComma(newTempPan)//panNo-1 completed

	//panNo -2
	var tempPanNoArray = panNo2.split(";");
	var newTempPan1 = "";
	var party2Size = partyName2.split(",").length;
	for (var i = 0; i < party2Size; i++) {
		var temp = tempPanNoArray[i].split(",");
		if (temp[0] != '' && temp[0] != 'NA') {
			newTempPan1 = newTempPan1 + temp[0] + ",";
		} else if (temp[1] != '' && temp[1] != 'NA') {
			newTempPan1 = newTempPan1 + temp[1] + ",";
		}
		else
			newTempPan1 = newTempPan1 + "NA,";

	}
	newTempPan1 = newTempPan1.replace("undefined", "");
	panNo2 = removeExtraComma(newTempPan1)//panNo-2 completed





	//for update track tracking
	const trackColumnsValue = [];
	const columnName = [];
	const columnId = [];
	var rejectCheckboxs = document.getElementsByName('rejectCheckbox');
	for (var i = 0; i < rejectCheckboxs.length; i++) {
		if (rejectCheckboxs[i].checked) {
			var val = document.getElementById(rejectCheckboxs[i].value).value;

			///data for server
			columnId.push(rejectCheckboxs[i].value);//for js
			columnName.push(trackColumnNames[i]);//for district table reterive
			val = val.replaceAll(',', ';');
			trackColumnsValue.push(val);//for track
		}
	}

	//for update track tracking
	var trackUpdateRequest = {
		"trackColumnsValue": trackColumnsValue,
		"columnName": columnName,
		"columnId": columnId,
		"newParty1Count": newParty1Count,
"newParty2Count": newParty2Count
	};

	var balodData = {
		"fileId": fileId,
		"address1": address1,
		"address2": address2,
		"address1Hindi": address1Hindi,
		"address2Hindi": address2Hindi,
		"area": area,
		"houseNo": houseNo,
		"villageCode": villageCode,
		"wardName": wardName,
		"wardNameHindi": wardNameHindi,
		"tehsil": tehsil,
		"khasraNo": khasraNo,
		"pageFrom": pageFrom,
		"pageTo": pageTo,
		"dateOfRegistration": dateOfRegistration,
		"partyName1": partyName1,
		"partyName2": partyName2,
		"partyName1Hindi": partyName1Hindi,
		"partyName2Hindi": partyName2Hindi,
		"partyType1": partyType1,
		"partyType2": partyType2,
		"areaType": areaType,
		"areaName": areaName,
		"bookNo": bookNo,
		"relativeType1": relativeType1,
		"relativeType2": relativeType2,
		"relativeName1": relativeName1,
		"relativeName2": relativeName2,
		"relativeName1Hindi": relativeName1Hindi,
		"relativeName2Hindi": relativeName2Hindi,
		"areaUnit": areaUnit,
		"panNo1": panNo1,
		"panNo2": panNo2,
		"sex1": sex1,
		"sex2": sex2,
		"srLocation": srLocation,
		"registrationDistrict": registrationDistrict,
		"revenueDistrict": revenueDistrict,
		"volumeNo": volumeNo,
		"caste1": caste1,
		"caste2": caste2,
		"documentNo": documentNo,
		"documentType": documentType,
		"marketValue": marketValue,
		"saleValue": saleValue,
		"stampDuty": stampDuty,
		"registrationFee": registrationFee,
		"villageName": villageName,
		"villageNameHindi": villageNameHindi,
		"halkaNo": halkaNo,

		"district": district,
		"subDistrict": subDistrict,
		"sno": sno,
		"location": location,
		"uploadDate": uploadDate,
		"verifiedBy": verifiedBy,
		"verifiedDate": verifiedDate,
		"comments": comments,
		"reasons": reasons,
		"totalPage": totalPage,
		"status": status,
		"uploadedBy": uploadedBy,
		//update track
		"trackUpdateRequest": trackUpdateRequest
	};
	var balod = JSON.stringify(balodData);
	$
		.ajax({
			type: "POST",
			url: "updateMetaDataForVerify",
			contentType: "application/json;charset=utf-8",
			cache: false,
			data: balod,
			success: function(response) {
				document.getElementById('id01').style.display = 'none';
                document.getElementById('updateMetaData1Button').disabled = false;
				try {
					var table4 = document.getElementById('updateMetaDataTable1');
					var rowCount4 = table4.rows.length;
					for (var i = 13; i < rowCount4 - 1;) {
						table4.deleteRow(i);
						rowCount4--;
					}
				} catch (e) {
					alert(e);
				}
				//Delete From statisc resourse File open
				closeUpdateForm1();
				
				document.getElementById('loaderG').style.display = 'none';
				setContent('You are successfully update this files.');
				setTimeout(function() {
				document.location.reload()
			}, 500);
			},
			error: function(error) {
				console.log(error);
				document.getElementById('loaderG').style.display = 'none';
				document.getElementById('id01').style.display = 'none';
				try {
					var table4 = document.getElementById('updateMetaDataTable1');
					var rowCount4 = table4.rows.length;
					for (var i = 13; i < rowCount4 - 1;) {
						table4.deleteRow(i);
						rowCount4--;
					}
				} catch (e) {
				}
					//Delete From statisc resourse File open
				closeUpdateForm1();

				if (error.responseText != "MetaError") {
					setContent('You are successfully update this files.');
					setTimeout(function() {
				document.location.reload()
			}, 500);
				}
				else
					setContent('Hindi Meta Data contain English Word');

			}

		});
		

}



function setContent(content) {
	document.getElementById('authContentPara').innerHTML = content;
	document.getElementById('authModal').style.display = 'block';
}



function deleteTabaleExtraField() {
	try {
		var table4 = document.getElementById('updateMetaDataTable1');
		var rowCount4 = table4.rows.length;
		for (var i = 13; i < rowCount4 - 1;) {
			table4.deleteRow(i);
			rowCount4--;
		}

	} catch (e) {
	}
}

function closeUpdateForm1() {
	document.getElementById('id01').style.display = 'none';

	try {
		var table4 = document.getElementById('updateMetaDataTable1');
		var rowCount4 = table4.rows.length;
		for (var i = 13; i < rowCount4 - 1;) {
			table4.deleteRow(i);
			rowCount4--;
		}
		
		var fileId = document.getElementById("fileId1").value;
		
		$.ajax({
			type: "GET",
			url: "closeUpdateForm1",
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


/*for reject track*/
function createParty1ColumnName(input) {
	for (var i = 0; i <= input; i++) {
		trackColumnNames.push('partyName1');
		trackColumnNames.push('relativeType1');
		trackColumnNames.push('relativeName1');
		trackColumnNames.push('panNo1');
		trackColumnNames.push('aadhar1');
		trackColumnNames.push('address1');

	}
}

function createParty2ColumnName(input) {
	for (var i = 0; i <= input; i++) {
		trackColumnNames.push('partyName2');
		trackColumnNames.push('relativeType2');
		trackColumnNames.push('relativeName2');
		trackColumnNames.push('panNo2');
		trackColumnNames.push('aadhar2');
		trackColumnNames.push('address2');

	}
}





/*Updated :- Kamal
Api note:- this method used for translate english character to hindi
		   For Village Name and Ward Name
Date:- 09/12/2021 
*/

const optionGlobal = {};
const engWord = [];

var option, text, hindi, list, listGlobal;

function onTypeEnglish(engWord) {

	engWords = engWord;
	
	var district = document.getElementById('district1');

	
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
				document.getElementById('villageName1Hindi').value = myArr[0][text1];
				//showIt1(myArr[0][text1]);
			} else  //Condition false
			{
				//Translate words


			text = document.getElementById(engWord).value;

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


function showIt(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "villageName1") {
		document.getElementById('villageName1Hindi').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}
	else if (engWords == "wardName1") {
		document.getElementById('wardName1Hindi').value = val;
	}

}


/*Updated :- Kamal
Api note:- this method used for translate english Party Name to   hindi character party name           
Date:- 09/12/2021 
*/

/*note point:- Crating Five Times Party 1 Details*/

function onTypeEnglish1_0(engWord) {
	engWord = "partyName1_0"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt1_0&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt1_0(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName1_0") {
		document.getElementById('partyName1Hindi_0').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish11_0(engWord) {
	engWord = "relativeName1_0"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt11_0&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt11_0(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName1_0") {
		document.getElementById('relativeName1Hindi_0').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish111_0(engWord) {
	engWord = "address1_0"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt111_0&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt111_0(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address1_0") {
		document.getElementById('address1Hindi_0').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}

/*Party 1-2 Details*/


function onTypeEnglish1_1(engWord) {
	engWord = "partyName1_1"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt1_1&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt1_1(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName1_1") {
		document.getElementById('partyName1Hindi_1').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish11_1(engWord) {
	engWord = "relativeName1_1"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt11_1&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt11_1(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName1_1") {
		document.getElementById('relativeName1Hindi_1').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish111_1(engWord) {
	engWord = "address1_1"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt111_1&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt111_1(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address1_1") {
		document.getElementById('address1Hindi_1').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}

/*Party 1-3 Details*/

function onTypeEnglish1_2(engWord) {
	engWord = "partyName1_2"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt1_2&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt1_2(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName1_2") {
		document.getElementById('partyName1Hindi_2').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish11_2(engWord) {
	engWord = "relativeName1_2"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt11_2&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt11_2(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName1_2") {
		document.getElementById('relativeName1Hindi_2').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish111_2(engWord) {
	engWord = "address1_2"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt111_2&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt111_2(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address1_2") {
		document.getElementById('address1Hindi_2').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}



/*Party1-4 Details*/

function onTypeEnglish1_3(engWord) {
	engWord = "partyName1_3"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt1_3&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt1_3(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName1_3") {
		document.getElementById('partyName1Hindi_3').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish11_3(engWord) {
	engWord = "relativeName1_3"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt11_3&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt11_3(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName1_3") {
		document.getElementById('relativeName1Hindi_3').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish111_3(engWord) {
	engWord = "address1_3"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt111_3&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt111_3(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address1_3") {
		document.getElementById('address1Hindi_3').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}


/*Party 1-5 Details*/

function onTypeEnglish1_4(engWord) {
	engWord = "partyName1_4"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt1_4&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt1_4(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName1_4") {
		document.getElementById('partyName1Hindi_4').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish11_4(engWord) {
	engWord = "relativeName1_4"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt11_4&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt11_4(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName1_4") {
		document.getElementById('relativeName1Hindi_4').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish111_4(engWord) {
	engWord = "address1_4"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt111_4&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt111_4(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address1_4") {
		document.getElementById('address1Hindi_4').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}

/*Updated :- Kamal
Api note:- this method used for translate english Party Name to   hindi character party name           
Date:- 09/12/2021 
*/
/*Note point :- Party Type 2 Details */
/* Created four times Party type 2 Details*/

/*Party 2-1 Details */
function onTypeEnglish2_0(engWord) {
	engWord = "partyName2_0"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt2_0&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt2_0(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName2_0") {
		document.getElementById('partyName2Hindi_0').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish22_0(engWord) {
	engWord = "relativeName2_0"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt22_0&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt22_0(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName2_0") {
		document.getElementById('relativeName2Hindi_0').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish222_0(engWord) {
	engWord = "address2_0"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt222_0&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt222_0(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address2_0") {
		document.getElementById('address2Hindi_0').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}



/*Party 2-2 Details */
function onTypeEnglish2_1(engWord) {
	engWord = "partyName2_1"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt2_1&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt2_1(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName2_1") {
		document.getElementById('partyName2Hindi_1').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish22_1(engWord) {
	engWord = "relativeName2_1"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt22_1&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt22_1(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName2_1") {
		document.getElementById('relativeName2Hindi_1').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish222_1(engWord) {
	engWord = "address2_1"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt222_1&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt222_1(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address2_1") {
		document.getElementById('address2Hindi_1').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}


/*Party 2-3 Details */
function onTypeEnglish2_2(engWord) {
	engWord = "partyName2_2"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt2_2&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt2_2(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName2_2") {
		document.getElementById('partyName2Hindi_2').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish22_2(engWord) {
	engWord = "relativeName2_2"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt22_2&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt22_2(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName2_2") {
		document.getElementById('relativeName2Hindi_2').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish222_2(engWord) {
	engWord = "address2_2"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt222_2&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt222_2(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address2_2") {
		document.getElementById('address2Hindi_2').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}


/*Party 2-4 Details*/

function onTypeEnglish2_3(engWord) {
	engWord = "partyName2_3"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt2_3&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt2_3(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "partyName2_3") {
		document.getElementById('partyName2Hindi_3').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish22_3(engWord) {
	engWord = "relativeName2_3"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt22_3&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt22_3(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "relativeName2_3") {
		document.getElementById('relativeName2Hindi_3').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}
function onTypeEnglish222_3(engWord) {
	engWord = "address2_3"
	engWords = engWord;
	text = document.getElementById(engWord).value;

	var key = 'AIzaSyDIYVCbQfG-s6v_X4FliurgBdI6n0H2XY8';
	var source = "en";
	var dest = "hi";
	var url = 'https://www.googleapis.com/language/translate/v2?';
	url += 'key=' + key + '&source=' + source + '&target=' + dest + '&callback=showIt222_3&q=' + text;
	var script = document.createElement('script');
	script.type = 'text/javascript';
	script.src = url;
	document.getElementsByTagName('head')[0].appendChild(script);



}

function showIt222_3(response) {

	if (response.data)
		val = response.data.translations[0].translatedText;
	else
		alert("Error:" + response.error.message);
	if (engWords == "address2_3") {
		document.getElementById('address2Hindi_3').value = val;


		engWord.push(engWords);

		optionGlobal[engWord] = [{ [text]: val }];
		document.cookie = optionGlobal;


	}


}


function addressSame()
{
	
	for (var i = 0; i < count1; i++) {

		var addressData = document.getElementById('address1_' + i).value;
		var addressDataHindi="рди";
		/*var addressDataHindi = document.getElementById('address1Hindi_' + i).value;*/
		var addressCheckbox = document.getElementById('address1Same_' + i);
		if (addressCheckbox.checked == true) {
			var r = i + 1;
			document.getElementById('address1_' + r).value = addressData;
			document.getElementById('address1Hindi_' + r).value = addressDataHindi;

		}

	}
}

function relativeNameSame()
{
	
	for (var i = 0; i < count1; i++) {

		var relativeName = document.getElementById('relativeName1_' + i).value;
		var relativeNameHindi = document.getElementById('relativeName1Hindi_' + i).value;
		var relativeNameCheckbox = document.getElementById('relativeName1Same_' + i);
		if (relativeNameCheckbox.checked == true) {
			var r = i + 1;
			document.getElementById('relativeName1_' + r).value = relativeName;
			document.getElementById('relativeName1Hindi_' + r).value = relativeNameHindi;

		}

	}
}


function casteSame()
{
	
	for (var i = 0; i < count1; i++) {

		var caste1 = document.getElementById('caste1_' + i).value;
		var caste1Checkbox = document.getElementById('caste1Same_' + i);
		if (caste1Checkbox.checked == true) {
			var r = i + 1;
			document.getElementById('caste1_' + r).value = caste1;
		}

	}
}

function relativeTypeSame()
{
	
	for (var i = 0; i < count1; i++) {

		var relativeType1 = document.getElementById('relativeType1_' + i).value;
		var relativeType1Checkbox = document.getElementById('relativeType1Same_' + i);
		if (relativeType1Checkbox.checked == true) {
			var r = i + 1;
			document.getElementById('relativeType1_' + r).value = relativeType1;
		}

	}
}


function addressSame2()
{
	
	for (var i = 0; i < countParty2; i++) {

		var addressData = document.getElementById('address2_' + i).value;
		var addressDataHindi="рди";
		/*var addressDataHindi = document.getElementById('address2Hindi_' + i).value;*/
		var addressCheckbox = document.getElementById('address2Same_' + i);
		if (addressCheckbox.checked == true) {
			var r = i + 1;
			document.getElementById('address2_' + r).value = addressData;
			document.getElementById('address2Hindi_' + r).value = addressDataHindi;

		}

	}
}

function relativeNameSame2()
{
	
	for (var i = 0; i < countParty2; i++) {

		var relativeName = document.getElementById('relativeName2_' + i).value;
		var relativeNameHindi = document.getElementById('relativeName2Hindi_' + i).value;
		var relativeNameCheckbox = document.getElementById('relativeName2Same_' + i);
		if (relativeNameCheckbox.checked == true) {
			var r = i + 1;
			document.getElementById('relativeName2_' + r).value = relativeName;
			document.getElementById('relativeName2Hindi_' + r).value = relativeNameHindi;

		}

	}
}


function casteSame2()
{
	for (var i = 0; i < countParty2; i++) {

		var caste2 = document.getElementById('caste2_' + i).value;
		var caste2Checkbox = document.getElementById('caste2Same_' + i);
		if (caste2Checkbox.checked == true) {
			var r = i + 1;
			document.getElementById('caste2_' + r).value = caste2;
		}

	}
}

function relativeTypeSame2()
{
	
	for (var i = 0; i < countParty2; i++) {

		var relativeType2 = document.getElementById('relativeType2_' + i).value;
		var relativeType2Checkbox = document.getElementById('relativeType2Same_' + i);
		if (relativeType2Checkbox.checked == true) {
			var r = i + 1;
			document.getElementById('relativeType2_' + r).value = relativeType2;
		}

	}
}

function addNewParty(partyType)
{

	var trParty1 = document.getElementById('updateMetaDataTableTr2');
  
    var newElement = document.createElement('tr');
    newElement.id = "9";
    trParty1.parentNode.insertBefore(newElement, trParty1);
   
   
	var td1 = document.createElement('td');
	var td2 = document.createElement('td');
	var td3 = document.createElement('td');
	var td4 = document.createElement('td');

    
    td1.innerHTML += '<label style="color:#567080;display:none;">Party Type:</label><br><input type="text" id=' + "partyType1_" + count + "" + ' name=' + "partyType1_" + count + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;display:none;height: 30px;  required="true" list="partyTypes1"/>';
	td2.innerHTML += '<label style="color:#567080;">Party Name:</label><br><input type="text" id=' + "partyName1_" + count + "" + ' name=' + "partyName1_" + count + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;height: 30px;  required="true"  />';
	td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input type="text"  id=' + "partyName1Hindi_" + count + "" + ' name=' + "partyName1Hindi_" + count + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;height: 30px ; required="true" onkeypress="virtualKeyboard3(' + "partyName1Hindi_" + count + "" + ')"/>';
	td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><br><input type="text" id=' + "relativeType1_" + count + "" + ' name=' + "relativeType1_" + count + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;height: 30px ; required="true" list="relativeTypes1" /><br>';
    
        newElement.appendChild(td1);
		newElement.appendChild(td2);
		newElement.appendChild(td3);
		newElement.appendChild(td4);
    
    
    var newElement1 = document.createElement('tr');
     newElement.id = "10";
    trParty1.parentNode.insertBefore(newElement1, trParty1);
    
    var td5 = document.createElement('td');
	var td6 = document.createElement('td');
	var td7 = document.createElement('td');
	var td8 = document.createElement('td');

	td5.innerHTML += '<label style="color:#567080;">Relative Name:</label><br><input type="text" id=' + "relativeName1_" + count + "" + ' name=' + "relativeName1_" + count + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px ;" required="true" /><label style="color:#567080;">Same Relative In Next</label><input type="checkbox" name="sameRelative" id=' + "relativeName1Same_" + count + "" + ' onclick="realtiveNameSame();">';
	td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input type="text" id=' + "relativeName1Hindi_" + count + "" + ' name=' + "relativeName1Hindi_" + count + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px; required="true" onkeypress="virtualKeyboard3(' + "relativeName1Hindi_" + count + "" + ')" />';
	td7.innerHTML += '<label style="color:#567080;">Pan No:</label><br><input type="text" id=' + "addPanNo1_" + count + "" + ' name=' + "addPanNo1_" + count + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px; required="true"/>';
	td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><br><input type="text" id=' + "addAdhaarNo1_" + count + "" + ' name=' + "addAdhaarNo1_" + count + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;  required="true" />';
    
        newElement1.appendChild(td5);
		newElement1.appendChild(td6);
		newElement1.appendChild(td7);
		newElement1.appendChild(td8);
    
    
	
    var newElement2 = document.createElement('tr');
     newElement.id = "11";
    trParty1.parentNode.insertBefore(newElement2, trParty1);
    
    
    var td9 = document.createElement('td');
	var td10 = document.createElement('td');
	var td11= document.createElement('td');
    
	td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input type="text" id=' + "addSex1_" + count + "" + ' name=' + "addSex1_" + count + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px; " required="true" list="sex11"/>';
	td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input type="text" id=' + "addCaste1_" + count + "" + ' name=' + "addCaste1_" + count + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="Castes1" /><label style="color:#567080;">Same Caste In Next</label><input type="checkbox" name="sameCaste" id=' + "caste1Same_" + count + "" + ' onclick="casteSame();">';
	td11.innerHTML += '<label style="color:#567080;">Address:</label><br><textarea id=' + "addAddress1_" + count + "" + ' name=' + "addAddress1_" + count + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 70px;" required="true"></textarea><label style="color:#567080;">Same Address In Next</label><input type="checkbox" name="sameAddress" id=' + "address1Same_" + count + "" + ' onclick="addressSame();">';
	
								
	
	   newElement2.appendChild(td9);
		newElement2.appendChild(td10);
		newElement2.appendChild(td11);
	
	    count++;	
		count1++;	
	
}

/**********************************************************************************/

function addNewParty1()
{
	
   var table = document.getElementById('updateMetaDataTable1');

	var trParty2Count = document.getElementById('updateMetaDataTable1').rows.length;
	var trParty2 = document.getElementById('updateMetaDataTable1').rows[trParty2Count-1];
	var newElement = document.createElement('tr');
    newElement.id = "9";
    trParty2.parentNode.insertBefore(newElement, trParty2);
    
    
	var td1 = document.createElement('td');
	var td2 = document.createElement('td');
	var td3 = document.createElement('td');
	var td4 = document.createElement('td');

    
    td1.innerHTML += '<label style="color:#567080;display:none;">Party Type:</label><br><input type="text" id=' + "addPartyType2_" + count2 + "" + ' name=' + "addPartyType2_" + count2 + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;display:none;height: 30px;" required="true" list="partyTypes1" />';
	td2.innerHTML += '<label style="color:#567080;">Party Name:</label><br><input type="text" id=' + "addPartyName2_" + count2 + "" + ' name=' + "addPartyName2_" + count2 + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"  />';
	td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input type="text"  id=' + "addPartyNameHindi2_" + count2 + "" + ' name=' + "addPartyNameHindi2_" + count2 + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;height: 30px" required="true" onkeypress="virtualKeyboard3(' + "addPartyNameHindi2_" + count2 + "" + ')" />';
	td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><br><input type="text" id=' + "addRelativeType2_" + count2 + "" + ' name=' + "addRelativeType2_" + count2 + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 25px;font: 12px Arial, Helvetica,sans-serif;height: 30px ;" required="true" list="relativeTypes1" /><br>';
    
        newElement.appendChild(td1);
		newElement.appendChild(td2);
		newElement.appendChild(td3);
		newElement.appendChild(td4);
    

 
    var newElement1 = document.createElement('tr');
    newElement1.id = "10";
    trParty2.parentNode.insertBefore(newElement1, trParty2);
    
    var td5 = document.createElement('td');
	var td6 = document.createElement('td');
	var td7 = document.createElement('td');
	var td8 = document.createElement('td');
    
    td5.innerHTML += '<label style="color:#567080;">Relative Name:</label><br><input type="text" id=' + "addRelativeName2_" + count2 + "" + ' name=' + "addRelativeName2_" + count2 + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px ;" required="true" />';
	td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input type="text" id=' + "addRelativeNameHindi2_" + count2 + "" + ' name=' + "addRelativeNameHindi2_" + count2 + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height:30px" required="true" onkeypress="virtualKeyboard3(' + "addRelativeNameHindi2_" + count2 + "" + ')" />';
	td7.innerHTML += '<label style="color:#567080;">Pan No:</label><br><input type="text" id=' + "addPanNo2_" + count2 + "" + ' name=' + "addPanNo2_" + count2 + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
	td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><br><input type="text" id=' + "addAdhaarNo2_" + count2 + "" + ' name=' + "addAdhaarNo2_" + count2 + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px; required="true" />';
   
        newElement1.appendChild(td5);
		newElement1.appendChild(td6);
		newElement1.appendChild(td7);
		newElement1.appendChild(td8);
    
   
    
    var newElement2 = document.createElement('tr');
    newElement1.id = "11";
    trParty2.parentNode.insertBefore(newElement2, trParty2);
	
    var td9 = document.createElement('td');
	var td10 = document.createElement('td');
	var td11= document.createElement('td');
    
	td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input type="text" id=' + "addSex2_" + count2 + "" + ' name=' + "addSex2_" + count2 + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="sex11"/>';
	td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input type="text" id=' + "addCaste2_" + count2 + "" + ' name=' + "addCaste2_" + count2 + "" + '  style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" list="Castes1" />';
	td11.innerHTML += '<label style="color:#567080;">Address:</label><br><textarea id=' + "addAddress2_" + count2 + "" + ' name=' + "addAddress2_" + count2 + "" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 70px;" required="true"/>';

        newElement2.appendChild(td9);
		newElement2.appendChild(td10);
		newElement2.appendChild(td11);

	
	
	
	count2++;	
	
	
}

function removeExtraComma(value)
{
	while (value.includes(",,"))
		value = value.replace(",,", ",");

	// remove first coma
	value = value.startsWith(",") ? value.substring(1) : value;
	// remove last coma
	value = value.endsWith(",") ? value.substring(0, value.length - 1) : value;
	return value.trim();

}

function getLastValueFromArray(value, index) {
	if (index <= 0)
		return value[0];

	try {
		if (value[index] === undefined || value[index] === '@' || value[index] === '')
			return getLastValueFromArray(value, index - 1);
		return value[index];
	}
	catch (err) {
		return getLastValueFromArray(value, index - 1);
	}
}
