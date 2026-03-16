var request, pos, fileId, noteCount, corrCount, currentNote, userLocation, currentCorr, currentSno, currentAlloteeName, printLr, sno, bankName, file,status,SubDistrict,district;

$.fn.dataTable.ext.errMode = 'none';

function toggle1(source) {
	var checkboxes = document.querySelectorAll('input[type="checkbox"]');
	for (var i = 0; i < checkboxes.length; i++) {
		if (checkboxes[i] != source)
			checkboxes[i].checked = source.checked;
	}
}

function changeStatus(fileId,sno,temp,status,district,SubDist){

	$.ajax({
			type: "POST",
			url: "changeStatus",
			data: "fileId=" + fileId + "&sno=" + sno + "&status=" + status + "&SubDistrict=" + SubDist + "&district=" + district,
			success: function(response) {
		
				console.log(response);
			
		
			},

			error: function(error) {
				
				
				console.log(error);
				
				
			}

		});



}

//update by ankush
function approveAll() {
	//snos1
	document.getElementById("statusBut").value = "All Approved";
	var isChecked = $("input[type=checkbox]").is(":checked");

	var allCheckBox = document.getElementsByName('snos1');
	var isCheckBoxChecked = false;
	for (var i = 0; i < allCheckBox.length; i++) {
		isCheckBoxChecked = allCheckBox[i].checked;
		if (isCheckBoxChecked)
			break;
	}

	if (isChecked == true && isCheckBoxChecked) {
		document.getElementById('reportForm').submit();
			document.getElementById("statusBut").value="";

		//remove selected 
		for (var i = 0; i < allCheckBox.length; i++) {
			isCheckBoxChecked = allCheckBox[i].checked;
			if (isCheckBoxChecked) {
				document.getElementById('recordTable').deleteRow(i + 1);
				i = i - 1;;
			}
		}
	}
	else {
		setContent('Please select records. by check checkbox');
	}
}

function report(sno, right, flage, statusBut, subDistrict) {
		document.getElementById('reportForm').submit();
}

//Pending, Approved and Rejected
function report1(sno, right, flage, statusBut, subDistrict, district) {
	window.location = "generateReports1?status=" + statusBut + "&subDistrict=" + subDistrict + "&district=" + district;
}



function retreiveBalod(page) {



	if (document.forms["BalodForm"]["fileId"].value != 'undefined')
		var fileId = document.forms["BalodForm"]["fileId"].value;
	var uploadedBy = document.forms["BalodForm"]["uploadedBy"].value;
	var uploadDate = document.forms["BalodForm"]["uploadDate"].value;

	//update by ankush
	var status = document.forms["BalodForm"]["status"].value;

	var volumeNo = document.forms["BalodForm"]["volumeNo"].value;
	var bookNo = document.forms["BalodForm"]["bookNo"].value;
	var documentNo = document.forms["BalodForm"]["documentNo"].value;
	var pageFrom = document.forms["BalodForm"]["pageFrom"].value;
	var pageTo = document.forms["BalodForm"]["pageTo"].value;
	//	var dateOfRegistration = document.forms["BalodForm"]["dateOfRegistration"].value;
	var documentType = document.forms["BalodForm"]["documentType"].value;
	var registrationDistrict = document.forms["BalodForm"]["registrationDistrict"].value;
	var srLocation = document.forms["BalodForm"]["srLocation"].value;
	var revenueDistrict = document.forms["BalodForm"]["revenueDistrict"].value;
	var marketValue = document.forms["BalodForm"]["marketValue"].value;
	var saleValue = document.forms["BalodForm"]["saleValue"].value;
	var stampDuty = document.forms["BalodForm"]["stampDuty"].value;
	var registrationFee = document.forms["BalodForm"]["registrationFee"].value;
	var tehsil = document.forms["BalodForm"]["tehsil"].value;
	var areaType = document.forms["BalodForm"]["areaType"].value;
	var villageName = document.forms["BalodForm"]["villageName"].value;
	var wardName = document.forms["BalodForm"]["wardName"].value;

	var villageNameHindi = document.forms["BalodForm"]["villageNameHindi"].value;
	var wardNameHindi = document.forms["BalodForm"]["wardNameHindi"].value;

	var areaName = document.forms["BalodForm"]["areaName"].value;
	var houseNo = document.forms["BalodForm"]["houseNo"].value;
	var halkaNo = document.forms["BalodForm"]["halkaNo"].value;
	var villageCode = document.forms["BalodForm"]["villageCode"].value;
	var khasraNo = document.forms["BalodForm"]["khasraNo"].value;
	var area = document.forms["BalodForm"]["area"].value;
	var areaUnit = document.forms["BalodForm"]["areaUnit"].value;
	var partyName1 = document.forms["BalodForm"]["partyName1"].value;
	var partyName2 = document.forms["BalodForm"]["partyName2"].value;

	var partyName1Hindi = document.forms["BalodForm"]["partyName1Hindi"].value;
	var partyName2Hindi = document.forms["BalodForm"]["partyName2Hindi"].value;

	var partyType1 = document.forms["BalodForm"]["partyType1"].value;
	var partyType2 = document.forms["BalodForm"]["partyType2"].value;
	var panNo1 = document.forms["BalodForm"]["panNo1"].value;
	var panNo2 = document.forms["BalodForm"]["panNo2"].value;
	var sex1 = document.forms["BalodForm"]["sex1"].value;
	var sex2 = document.forms["BalodForm"]["sex2"].value;
	var caste1 = document.forms["BalodForm"]["caste1"].value;
	var caste2 = document.forms["BalodForm"]["caste2"].value;
	var relativeType1 = document.forms["BalodForm"]["relativeType1"].value;
	var relativeName1 = document.forms["BalodForm"]["relativeName1"].value;

	var relativeName1Hindi = document.forms["BalodForm"]["relativeName1Hindi"].value;

	var relativeType2 = document.forms["BalodForm"]["relativeType2"].value;
	var relativeName2 = document.forms["BalodForm"]["relativeName2"].value;

	var relativeName2Hindi = document.forms["BalodForm"]["relativeName2Hindi"].value;

	var address1 = document.forms["BalodForm"]["address1"].value;
	var address2 = document.forms["BalodForm"]["address2"].value;

	var address1Hindi = document.forms["BalodForm"]["address1Hindi"].value;
	var address2Hindi = document.forms["BalodForm"]["address2Hindi"].value;

	var district = document.forms["BalodForm"]["district"].value;
	var subDistrict = document.forms["BalodForm"]["subDistrict"].value;
	var fromDateOfReg = document.forms["BalodForm"]["fromDateOfReg"].value;
	var toDateOfReg = document.forms["BalodForm"]["toDateOfReg"].value;

	

	if ((fromDateOfReg == "" && toDateOfReg == "")) {
		var dateOfRegistration = "";
	}
	else {
		var dateOfRegistration = fromDateOfReg + "#" + toDateOfReg;
	}



	if (fileId == '' && uploadedBy == '' && uploadDate == '' && volumeNo == '' && bookNo == '' && documentNo == '' && pageFrom == ''
		&& pageTo == '' && dateOfRegistration == '' && documentType == '' && registrationDistrict == '' && srLocation == '' && revenueDistrict == '' && marketValue == ''
		&& saleValue == '' && stampDuty == '' && registrationFee == '' && tehsil == '' && areaType == '' && villageName == '' && wardName == ''
		&& villageNameHindi == '' && wardNameHindi == '' && areaName == '' && houseNo == '' && halkaNo == ''
		&& villageCode == '' && khasraNo == '' && area == '' && areaUnit == '' && partyName1 == '' && partyName2 == '' && partyName1Hindi == ''
		&& partyName2Hindi == '' && partyType1 == '' && partyType2 == '' && panNo1 == '' && panNo2 == '' && sex1 == '' && sex2 == ''
		&& caste1 == '' && caste2 == '' && relativeType1 == '' && relativeName1 == '' && relativeName1Hindi == ''
		&& relativeType2 == '' && relativeName2 == '' && relativeName2Hindi == '' && address1 == '' && address2 == '' && address1Hindi == '' && address2Hindi == ''
		&& fromDateOfReg == '' && toDateOfReg == '' && documentType == '' && status == ''
	) {
		//if direct click => direct search data
		// Preeti ==> 16-06-2022
			$.ajax({
			type: "POST",
			url: "retrieveLotsNo",
			data: "district=" + district + "&subDistrict=" + subDistrict,
			success: function(response) {
				console.log( JSON.stringify(response));
				document.getElementById("loaderReject").style.display = 'none';
				document.getElementById("rejectFileSuccess").style.display = 'block';
				document.getElementById("RejectForm").reset();
				setTimeout(function() {
					document.location.reload()
				}, 5000);
					closeUpdateForm1();
				
					document.getElementById("lotsNote").innerHTML='';
				
			},

			error: function(error) {
				
				document.getElementById("loaderReject").style.display = 'none';
				document.getElementById("rejectFileError").style.display = 'block';
				console.log(error);
					closeUpdateForm1();
				
			}

		});
		
	}
	else if ((fromDateOfReg == "" && toDateOfReg != "") || (fromDateOfReg != "" && toDateOfReg == "")) {
		setContent('Please select both registration Date!');
		return;
	}

	var balodData = {
		"fileId": fileId,
		"uploadedBy": uploadedBy,
		"uploadDate": uploadDate,
		"status": status,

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

		"page": page

	};
	var deleteButton = document.getElementById("DeleteButton").value;
	// var deleteButton=1;
	// alert("delete button value"+deleteButton);
	var balod = JSON.stringify(balodData);
	document.getElementById("loaderG").style.display = 'block';
	$.ajax({
		type: 'POST',
		url: 'retrieveBalod',
		processData: false,
		'contentType': 'application/json',
		data: balod,
		success: function(response) {

			var table = $('#recordTable').DataTable();
			table.destroy();
			document.getElementById("loaderG").style.display = 'none';           //reload image none while data get successfully 
			if (response.length != 0) {
				for (var i = 0; i < response.length; i++) {
					

					//For remove A in verify
					if (page == 'verify' && response[i].status == 'A') {
						
						i = i - 1;
					}
				}
				if (page == 'verify') {

					$('#recordTable').DataTable({

						data: response,

						'columns': [
							{
								"mRender": function(data, type, full) {
									return '<input type="checkbox" name="snos1" value="' + full.sno +
										'">';
								}
							},
							{
								"mRender": function(data, type, full) {
									return '<a href="#" onclick="updateFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "1" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">' + "" + full.fileId + "" + '</a>';
								}
							},
							{ "data": "uploadDate" },
							{ "data": "volumeNo" },
							{ "data": "bookNo" },
							{ "data": "documentNo" },
							{ "data": "pageFrom" },
							{ "data": "pageTo" },
							{ "data": "dateOfRegistration" },
							{ "data": "documentType" },
							{ "data": "registrationDistrict" },
							{ "data": "srLocation" },
							{ "data": "revenueDistrict" },
							{ "data": "marketValue" },
							{ "data": "saleValue" },
							{ "data": "stampDuty" },
							{ "data": "registrationFee" },
							{ "data": "tehsil" },
							{ "data": "areaType" },
							{ "data": "villageName" },
							{ "data": "villageNameHindi" },
							{ "data": "wardName" },
							{ "data": "wardNameHindi" },
							{ "data": "areaName" },
							{ "data": "houseNo" },
							{ "data": "halkaNo" },
							{ "data": "villageCode" },
							{ "data": "khasraNo" },
							{ "data": "area" },
							{ "data": "areaUnit" },
							{ "data": "partyType1" },
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[4];
								},
							},
							{ "data": "relativeType1" },
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[4];
								},
							},
							{ "data": "sex1" },
							{ "data": "panNo1" },
							{ "data": "caste1" },
							{ "data": "address1" },
							/*{ "data": "address1Hindi" },*/
							{ "data": "partyType2" },
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[4];
								},
							},
							{ "data": "relativeType2" },
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[4];
								},
							},
							{ "data": "sex2" },
							{ "data": "panNo2" },
							{ "data": "caste2" },
							{ "data": "address2" },
						/*	{ "data": "address2Hindi" },*/
							{ "data": "status" },
							{ "data": "verifiedBy" },
							{ "data": "verifiedDate" },
							{ "data": "reasons" },
							{ "data": "comments" },
							{
								"mRender": function(data, type, full) {
									return '<a href="#" onclick="viewFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">View</a>';
								} 
							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'A'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">A</a>';
									}
								}
							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'P'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">P</a>';
									}
								}

							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NP'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NP</a>';
									}
								}

							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NR'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NR</a>';
									}
								}

							},
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'R'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">R</a>';
									}
								}

							},
							
							
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="deleteFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">Delete File</a>-->'+ full.location;
									}
								}

							}

						]

					});


				}
				else if (page == 'retrieve') {
					document.getElementById("loaderG").style.display = 'none';           //reload image none while data get successfully 
					$('#recordTable').DataTable({
						data: response,
						'columns': [
							{
								"mRender": function(data, type, full) {
									return '<input type="checkbox" name="snos1" value="' + full.sno +
										'">';
								}
							},
							{
								"mRender": function(data, type, full) {
									return '<a href="#" onclick="updateFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "1" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">' + "" + full.fileId + "" + '</a>';
								}
							},
							{ "data": "VerifiedBy" },
							{ "data": "VerifiedDate" },
							{ "data": "uploadDate" },
							{ "data": "volumeNo" },
							{ "data": "bookNo" },
							{ "data": "documentNo" },
							{ "data": "pageFrom" },
							{ "data": "pageTo" },
							{ "data": "dateOfRegistration" },
							{ "data": "documentType" },
							{ "data": "registrationDistrict" },
							{ "data": "srLocation" },
							{ "data": "revenueDistrict" },
							{ "data": "marketValue" },
							{ "data": "saleValue" },
							{ "data": "stampDuty" },
							{ "data": "registrationFee" },
							{ "data": "tehsil" },
							{ "data": "areaType" },
							{ "data": "villageName" },
							{ "data": "villageNameHindi" },
							{ "data": "wardName" },
							{ "data": "wardNameHindi" },
							{ "data": "areaName" },
							{ "data": "houseNo" },
							{ "data": "halkaNo" },
							{ "data": "villageCode" },
							{ "data": "khasraNo" },
							{ "data": "area" },
							{ "data": "areaUnit" },
							{ "data": "partyType1" },
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName1Hindi.split(',')[4];
								},
							},
							{ "data": "relativeType1" },
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName1Hindi.split(',')[4];
								},
							},
							{ "data": "sex1" },
							{ "data": "panNo1" },
							{ "data": "caste1" },
							{ "data": "address1" },
							/*{ "data": "address1Hindi" },*/
							{ "data": "partyType2" },
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.partyName2Hindi.split(',')[4];
								},
							},
							{ "data": "relativeType2" },
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2.split(',')[4];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[0];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[1];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[2];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[3];
								},
							},
							{
								"mRender": function(data, type, full) {
									return full.relativeName2Hindi.split(',')[4];
								},
							},
							{ "data": "sex2" },
							{ "data": "panNo2" },
							{ "data": "caste2" },
							{ "data": "address2" },
						/*	{ "data": "address2Hindi" },*/
							{
								"mRender": function(data, type, full) {
									return '<a href="#" onclick="viewFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-eye" aria-hidden="true" style="color:blue"></i><a href="#" onclick="updateFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "1" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-pencil" aria-hidden="true" style="color:red"></i><a href="#" onclick="downloadFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "1" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-download" aria-hidden="true" style="color:green"></i><a href="#" onclick="printOut(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "1" + ',' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-print" aria-hidden="true" style="color:orange"></i>';
								}
							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'A'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">A</a>';
									}
								}

							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'P'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">P</a>';
									}
								}

							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NP'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NP</a>';
									}
								}

							},
							
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NR'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NR</a>';
									}
								}

							},
							{
								"mRender": function(data, type, full) {
									if (deleteButton === "1") {
										return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'R'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">R</a>';
									}
								}

							},
							
							

						]

					})


				}
				// var table = $('#recordTable').DataTable(); 
				//   table.ajax.reload();
				// $('#recordTable').DataTable().ajax.reload(data, false)
			}



			else if (response.length == 0) {
				$('#recordTable').DataTable({
					data: response,
				});
				document.getElementById("loaderG").style.display = 'none';           //reload image none while data get successfully 
				setContent('No Result Found!');
			}

		},
		error: function(error) {
			document.getElementById("loaderG").style.display = 'none';           //reload image none while data get successfully 
			setContent('No Result Found!');
		}
	});


};





// This var is the real column amount of your table (not zero-based).
var maxPathParts = 4;

function pathSplitter(pathPart) {
	

}



var fileId;
var district;

function viewFile(pos, sno, right, name, district, subDistrict) {
	updateFile(pos, sno, 2, district, subDistrict);
	file = pos;
	currentSno = sno;
	currentAlloteeName = name;
	if (right == 1) {
		var url = "viewFile?id=" + pos + "&sno=" + sno
			+ "&district=" + district + "&prFlage=null&name=" + name + "&subDistrict=" + subDistrict;
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		document.getElementById('id01').style.display = 'block';
		document.getElementById('noteDiv').innerHTML = '<p style="margin-top: 5%; font-size: 22px; font-family: cambria; text-align: center;">Opening...</p>';
		/* document.getElementById('corrDiv').innerHTML = '<p style="margin-top: 5%; font-size: 22px; font-family: cambria; text-align: center;">Opening Correspondence...</p>'; */
		try {
			request.onreadystatechange = setFile;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
		}
	}
}
/*Author:-  kamal
Api note:- this method is for delete button 
date:-07/12/2021
*/

function deleteFile(pos, sno, right, name, district, subDistrict) {

	//alert("Inside Delete File");
	file = pos;
	currentSno = sno;
	currentAlloteeName = name;

	if (right == 1) {
		var url = "deleteFile?id=" + pos + "&sno=" + sno
			+ "&district=" + district + "&prFlage=null&name=" + name + "&subDistrict=" + subDistrict;
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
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
function downloadFile(fileId, sno, right, district, subDistrict) {
	if (right == 1)
		window.location = "downloadFile?fileId=" + fileId + "&sno=" + sno
			+ "&district=" + district + "&subDistrict=" + subDistrict;
}





function printConf(type) {
	document.getElementById('printConfModal').style.display = 'block';
	if (type == 'R') {
		document.getElementById('commentForm1').style.display = 'block';
		document.getElementById('commentForm2').style.display = 'none';
	}
	if (type == 'A') {
		document.getElementById('commentForm2').style.display = 'block';
		document.getElementById('commentForm1').style.display = 'none';
	}
}
function printFile(printType) {
	if (printType == 'single') {
		if (printLr == 'L')
			singlePrint('note');
		else
			singlePrint('corr');
	} else
		printOut(fileId, currentSno, printLr, currentAlloteeName);
}
function printOut(fileId, sno, printLr, subdistrict, district, subdistrict1) {

	var url = "viewFile?id=" + fileId + "&sno=" + sno
		+ "&district=" + district + "&prFlage=print&name=" + currentAlloteeName + "&subDistrict=" + subdistrict1;
	setContent('Processing...');
	if (window.XMLHttpRequest)
		request = new XMLHttpRequest();
	else if (window.ActiveXObject)
		request = new ActiveXObject("Microsoft.XMLHTTP");
	try {
		request.onreadystatechange = setPrint;
		request.open("GET", url, true);
		request.send();
	} catch (e) {
	}

}
function setPrint() {
	if (request.readyState == 4) {
		var id = request.responseText;
		document.getElementById('printDiv').innerHTML = '<iframe id="pdf" src="staticResources/pdfs/' + id + '.pdf"></iframe>';
		var ifr = document.getElementById('pdf');
		document.getElementById('authModal').style.display = 'none';
		ifr.contentWindow.print();
	
	
	}
	setContentBox('Close Printing Window');
	
	
}


function setContentBox(content) {
	document.getElementById('authContentParag').innerHTML = content;
	document.getElementById('authModalDes').style.display = 'block';
}


function closePrintWindow(){
document.getElementById('authModalDes').style.display='none';
closeUpdateForm1();

}


function singlePrint(type) {
	var contentDiv = document.getElementById('singlePrintDiv');
	if (type == 'note')
		contentDiv.innerHTML = '<iframe id="singlePdf" src="staticResources/pdfs/' + fileId + 'L@' + currentNote + 'L@print.pdf"></iframe>';
	else
		contentDiv.innerHTML = '<iframe id="singlePdf" src="staticResources/pdfs/' + fileId + 'R@' + currentCorr + 'R@print.pdf"></iframe>';
	document.getElementById('singlePdf').contentWindow.print();
}
function firLas(type, page) {
	if (type == 'noteDiv') {
		if (page == 'fir')
			getPage(type, 1);
		else
			getPage(type, noteCount - 1);
	} else {
		if (page == 'fir')
			getPage(type, 1);
		else
			getPage(type, corrCount - 1);
	}
}
function setContent(content) {
	document.getElementById('authContentPara').innerHTML = content;
	document.getElementById('authModal').style.display = 'block';
}

function rejectFile() {
	var fileNum1 = document.forms["RejectForm"]["fileNum"].value;
	var userId1 = document.forms["RejectForm"]["userId"].value;
	var reasons1 = document.forms["RejectForm"]["reasons"].value;
	var comments1 = document.forms["RejectForm"]["comments"].value;
	var district = document.forms["RejectForm"]["district"].value;
	var type = document.forms["RejectForm"]["type"].value;

	document.getElementById("loaderReject").style.display = 'block';

	if (reasons1 == '') {
		document.getElementById("loaderReject").style.display = 'none';
		alert("Please select reason from dropdown.");
	}
	else if (comments1.length < 50 || comments1.length > 250) {
		document.getElementById("loaderReject").style.display = 'none';
		alert("Please enter minimum 50 char and maximum 250 char.");
	}
	else {
		$.ajax({
			type: "POST",
			url: "rejectFile",
			data: "fileNum=" + fileNum1 + "&comments=" + comments1 + "&reasons=" + reasons1
				+ "&userId=" + userId1 + "&type=" + type + "&district=" + district,
			success: function(response) {
				console.log(response);
				document.getElementById("loaderReject").style.display = 'none';
				document.getElementById("rejectFileSuccess").style.display = 'block';
				document.getElementById("RejectForm").reset();
				setTimeout(function() {
					document.location.reload()
				}, 5000);
					closeUpdateForm1();
				
					
				
			},

			error: function(error) {
				
				document.getElementById("loaderReject").style.display = 'none';
				document.getElementById("rejectFileError").style.display = 'block';
				console.log(error);
					closeUpdateForm1();
				
			}

		});
	}
}

function approveFile() {

	//update by ankush
	document.getElementById("approveBtnBalod").style.display = 'none';


	var fileNumA = document.forms["ApproveForm"]["fileNumA"].value;
	var userIdA = document.forms["ApproveForm"]["userId"].value;
	var district = document.forms["ApproveForm"]["district"].value;
	var type = document.forms["ApproveForm"]["type"].value;
	document.getElementById("loaderApprove").style.display = 'block';

    $.ajax({
        type: "POST",
        url: "approveFile",
        data: "fileNum=" + fileNumA + "&userId=" + userIdA + "&district=" + district + "&type=" + type,
        success: function(response) {
            closeUpdateForm1();
            document.getElementById("loaderApprove").style.display = 'none';
            document.getElementById("approveFileSuccess").style.display = 'block';
            document.getElementById("approveBtnBalod").style.display = 'block';

            var table = $('#mainInnerTableVerify').DataTable();

            if (table == null || table == undefined)
                table = $('#recordTable').DataTable({})


					table.rows().every( function ( rowIdx, tableLoop, rowLoop ) {
					   var data = this.data();
					   if(data.fileId == fileNumA){
					  	  data['status'] = 'A';
					   }
					   this.data(data);
					} );
					
			setTimeout(function() {
				document.getElementById("ApproveForm").reset();
				document.getElementById("approveFileSuccess").style.display = 'none';
				document.getElementById("commentForm2").style.display = 'none';
				document.getElementById("printConfModal").style.display = 'none';
			}, 3000);


		},

		error: function(error) {
			//closeUpdateForm1();
			//update by ankush
			document.getElementById("approveBtnBalod").style.display = 'block';
			document.getElementById("loaderApprove").style.display = 'none';
			document.getElementById("approveFileError").style.display = 'block';	
		}

	});
}


function myCommentBtn(fileNo, status) {
	$
		.ajax({
			type: "POST",
			url: "comments",
			cache: false,
			data: "fileNo=" + fileNo + "&status=" + status,
			dataType: "text/html;charset=utf-8",
			success: function(response) {
				alert(response);
			},
			error: function(error) {
				console.log(JSON.stringify(error));
				document.getElementById("myCommentModal").style.display = "block";
				document.getElementById("comment1").innerHTML = error.responseText
					.split("/")[0];
				document.getElementById("userId1").innerHTML = error.responseText
					.split("/")[1];

			}

		});
}

function myCommentModelClose() {
	document.getElementById("myCommentModal").style.display = "none";
}




function addPageSubmit() {

	var fileNo1 = document.getElementById("autoPPONo1");
	var sno = document.getElementById("sno1");
	var district = document.getElementById("district");
	var subdistrict = document.getElementById("type");
	document.getElementById("loaderAdd").style.display = 'block';
	// Get form
	var form = $('#addPageForms')[0];

	var data = new FormData(form);

	$.ajax({
		type: "POST",
		enctype: 'multipart/form-data',
		url: "addPage",
		data: data,
		//http://api.jquery.com/jQuery.ajax/
		//https://developer.mozilla.org/en-US/docs/Web/API/FormData/Using_FormData_Objects
		processData: false, //prevent jQuery from automatically transforming the data into a query string
		contentType: false,
		cache: false,
		timeout: 600000,
		success: function(response) {
			closeUpdateForm1();
			console.log(response);
			document.getElementById("loaderAdd").style.display = 'none';
			document.getElementById("id01").innerHTML = document.getElementById("id01").innerHTML;
			viewFile(fileNo1.value, sno.value, 1, "subDistrict", district.value, subdistrict.value)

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
			url: 'deletePage?district='
				+ districtDelete + '&type='
				+ typeDelete + '&fileId=' + autoFileId
				+ '&pageNo=' + pageNoDelete
			,
			cache: false,
			success: function(response) {
				closeUpdateForm1();
				console.log(response);
				document.getElementById("loaderDelete").style.display = 'none';
				document.getElementById("id01").innerHTML = document.getElementById("id01").innerHTML;
				viewFile(autoFileId, sno.value, 1, "subDistrict", districtDelete, typeDelete)

				//Success validation  and form reset
				document.getElementById("deletePageSuccess").style.display = 'block';
				document.getElementById("deletePageForms").reset();

			},

			error: function(error) {
				closeUpdateForm1();
				//error validation 
				document.getElementById("loaderDelete").style.display = 'none';
				document.getElementById("deletePageError").style.display = 'block';

			}

		});


}
var rejectColumnId;
function updateFile(fileId, sno, right, district, subDistrict) {

	if (right == 1 || right == 2)
		$
			.ajax({
				type: "POST",
				contentType: "application/json",
				url: "updateFile?sno=" + sno + "&district=" + district + "&subDistrict=" + subDistrict,
				dataType: 'json',
				success: function(response) {
					console.log(response.rejectColumn);
					rejectColumnId = response.rejectColumn;
					if (right == 1)
						document.getElementById('id02').style.display = 'block';
					$(sno1).val(response.department[0].sno);
					$(fileId1).val(response.department[0].fileId);
					$(volumeNo1).val(response.department[0].volumeNo);
					$(bookNo1).val(response.department[0].bookNo);
					$(documentNo1).val(response.department[0].documentNo);
					$(pageFrom1).val(response.department[0].pageFrom);
					$(pageTo1).val(response.department[0].pageTo);
					if (response.department[0].dateOfRegistration != null){
						try {
							if (response.department[0].dateOfRegistration.split('-')[0].length == 4) {
							$(dateOfRegistration1).val(response.department[0].dateOfRegistration.split('-').reverse().join('-'));
							}
							else {
							$(dateOfRegistration1).val(response.department[0].dateOfRegistration);
							
							}
							} catch (error) { }
					}
						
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

					var rejectCheckboxs = document.getElementsByName('rejectCheckbox');
					for (var i = 0; i < rejectCheckboxs.length; i++) {
						var checkBoxValue = rejectCheckboxs[i].value;
						if (rejectColumnId.some(columnId => checkBoxValue === columnId)) {
							rejectCheckboxs[i].checked = true
						}
						else {
							rejectCheckboxs[i].checked = false;
						}
					}

				},
				error: function(error) {
					console.log(error);
					if (right != 2)
						setContent('You are not authorized to update files.');
				}

			});


}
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
	var adhaarcontainer = [];
	var pancontainer = [];

	var adhaarcontainer1 = [];
	var pancontainer1 = [];

	count1 = (partyValues.partyName1.match(/,/g) || []).length;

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
		var ids = "";
		var partyType1 = partyValues.partyType1.split(',')[i] === undefined ? '' : partyValues.partyType1.split(',')[i];
		td1.innerHTML += '<label style="color:#567080;">Party Type:</label><br><input id=' + "partyType1_" + i + "" + ' name=' + "partyType1_" + i + "" + '  value=' + "'" + partyType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var partyName1 = partyValues.partyName1.split(',')[i] === undefined ? '' : partyValues.partyName1.split(',')[i];
		td2.innerHTML += '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName1_' + i + '" /><br><input id=' + "partyName1_" + i + "" + ' name=' + "partyName1_" + i + "" + '   value=' + "'" + partyName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var partyName1Hindi = partyValues.partyName1Hindi.split(',')[i] === undefined ? '' : partyValues.partyName1Hindi.split(',')[i];
		ids = "'partyName1Hindi_" + i + "'";
		td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input id=' + "partyName1Hindi_" + i + "" + ' name=' + "partyName1Hindi_" + i + "" + '   value=' + "'" + partyName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
		var relativeType1 = partyValues.relativeType1.split(',')[i] === undefined ? '' : partyValues.relativeType1.split(',')[i];
		td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType1_' + i + '" /><br><input id=' + "relativeType1_" + i + "" + ' name=' + "relativeType1_" + i + "" + '   value=' + "'" + relativeType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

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

		var relativeName1 = partyValues.relativeName1.split(',')[i] === undefined ? '' : partyValues.relativeName1.split(',')[i];
		td5.innerHTML += '<label style="color:#567080;">Relative Name:  <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName1_' + i + '" /> </label><br><input id=' + "relativeName1_" + i + "" + ' name=' + "relativeName1_" + i + "" + '  value=' + "'" + relativeName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var relativeName1Hindi = partyValues.relativeName1Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName1Hindi.split(',')[i];
		ids = "'relativeName1Hindi_" + i + "'";
		td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input id=' + "relativeName1Hindi_" + i + "" + ' name=' + "relativeName1Hindi_" + i + "" + '   value=' + "'" + relativeName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';

		//devloped by rakesh 

		// var regExp = /[a-zA-Z]/g;





		var panNo1 = partyValues.panNo1.split(',')[i] === undefined ? '' : partyValues.panNo1.split(',')[i];




		if (partyValues.panNo1.indexOf(',') >= 0) {

			var nameArr = partyValues.panNo1.split(',');

		}

		else if (partyValues.panNo1.indexOf('/') > 0) {

			var nameArr = partyValues.panNo1.split('/');

		}

		else {
			var nameArr = partyValues.panNo1.split('/');
		}


		var pan1 = "";
		var adhaar1 = "";



		if (nameArr[i] !== undefined) {

			for (var m = 0; m < nameArr.length; m++) {
				if (nameArr[m].match("^[0-9]+$")) {

					if (adhaarcontainer.indexOf(nameArr[m]) !== -1) {

					}
					else {
						adhaarcontainer.push(nameArr[m]);


						adhaar1 = nameArr[m];

						break;
					}

				}
			}



			for (var m = 0; m < nameArr.length; m++) {
				if (/[a-zA-Z]/g.test(nameArr[m])) {
					if (pancontainer.indexOf(nameArr[m]) !== -1) {

					}
					else {
						pancontainer.push(nameArr[m]);
						pan1 = nameArr[m];

						break;

					}

				}


			}

		}

		td7.innerHTML += '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo1_' + i + '" /><br><input id=' + "panNo1_" + i + "" + ' name=' + "panNo1_" + i + "" + '   value=' + "'" + pan1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="adhaarNo1_' + i + '" /><br><input id=' + "adhaarNo1_" + i + "" + ' name=' + "adhaarNo1_" + i + "" + '   value=' + "'" + adhaar1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var sex1 = partyValues.sex1.split(',')[i] === undefined ? '' : partyValues.sex1.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex1_" + i + "" + ' name=' + "sex1_" + i + "" + '   value=' + "'" + sex1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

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

		var sex1 = partyValues.sex1.split(',')[i] === undefined ? '' : partyValues.sex1.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex1_" + i + "" + ' name=' + "sex1_" + i + "" + '   value=' + "'" + sex1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

		var caste1 = partyValues.caste1.split(',')[i] === undefined ? '' : partyValues.caste1.split(',')[i];
		td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input id=' + "caste1_" + i + "" + ' name=' + "caste1_" + i + "" + '   value=' + "'" + caste1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var address1 = partyValues.address1.split(',')[i] === undefined ? '' : partyValues.address1.split(',')[i];

		td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address1_' + i + '" /><br><textarea id=' + "address1_" + i + "" + ' name=' + "address1_" + i + "" + '   value=' + "'" + address1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true" rows="4"  autocomplete="off" >' + address1 + '</textarea>';

		var address1Hindi = partyValues.address1Hindi.split(',')[i] === undefined ? '' : partyValues.address1Hindi.split(',')[i];
		ids = "'address1Hindi_" + i + "'";
		td12.innerHTML += '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address1Hindi_" + i + "" + ' name=' + "address1Hindi_" + i + "" + '   value=' + "'" + address1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif; display:none ;" required="true"  rows="4" onkeypress="virtualKeyboard1(' + ids + ');">' + address1Hindi + '</textarea>';


		tr2.appendChild(td9);
		tr2.appendChild(td10);
		tr2.appendChild(td11);
		tr2.appendChild(td12);
		pan1 = "";
		adhaar1 = "";


	}

	var rowCount5 = table.rows.length;
	var tr13 = table.insertRow(rowCount5 - 1);
	var td13 = document.createElement('td');
	td13.innerHTML += '<b>Party 2 Details:</b><br>';
	td13.id = "partyType2";
	tr13.appendChild(td13);

	countParty2 = (partyValues.partyName2.match(/,/g) || []).length;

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
		td1.innerHTML += '<label style="color:#567080;">Party Type:</label><br><input id=' + "partyType2_" + i + "" + ' name=' + "partyType2_" + i + "" + '   value=' + "'" + partyType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var partyName2 = partyValues.partyName2.split(',')[i] === undefined ? '' : partyValues.partyName2.split(',')[i];
		td2.innerHTML += '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName2_' + i + '" /><br><input id=' + "partyName2_" + i + "" + ' name=' + "partyName2_" + i + "" + '   value=' + "'" + partyName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var partyName2Hindi = partyValues.partyName2Hindi.split(',')[i] === undefined ? '' : partyValues.partyName2Hindi.split(',')[i];
		ids = "'partyName2Hindi_" + i + "'";
		td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input id=' + "partyName2Hindi_" + i + "" + ' name=' + "partyName2Hindi_" + i + "" + '   value=' + "'" + partyName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
		var relativeType2 = partyValues.relativeType2.split(',')[i] === undefined ? '' : partyValues.relativeType2.split(',')[i];
		td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType2_' + i + '" /><br><input id=' + "relativeType2_" + i + "" + ' name=' + "relativeType2_" + i + "" + '   value=' + "'" + relativeType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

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



		if (partyValues.panNo2.indexOf(',') >= 0) {

			var nameArr1 = partyValues.panNo2.split(',');

		}

		else if (partyValues.panNo2.indexOf('/') > 0) {

			var nameArr1 = partyValues.panNo2.split('/');

		}
		else {
			var nameArr1 = partyValues.panNo2.split('/');
		}

		var pan2 = "";
		var adhaar2 = "";


		if (nameArr1[i] !== undefined) {

			for (var m = 0; m < nameArr1.length; m++) {
				if (nameArr1[m].match("^[0-9]+$")) {

					if (adhaarcontainer1.indexOf(nameArr1[m]) !== -1) {

					}
					else {
						adhaarcontainer1.push(nameArr1[m]);


						adhaar2 = nameArr1[m];

						break;
					}

				}
			}



			for (var m = 0; m < nameArr1.length; m++) {
				if (/[a-zA-Z]/g.test(nameArr1[m])) {
					if (pancontainer1.indexOf(nameArr1[m]) !== -1) {

					}
					else {
						pancontainer1.push(nameArr1[m]);
						pan2 = nameArr1[m];

						break;

					}

				}

			}


		}

		var relativeName2 = partyValues.relativeName2.split(',')[i] === undefined ? '' : partyValues.relativeName2.split(',')[i];
		td5.innerHTML += '<label style="color:#567080;">Relative Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName2_' + i + '" /><br><input id=' + "relativeName2_" + i + "" + ' name=' + "relativeName2_" + i + "" + '   value=' + "'" + relativeName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var relativeName2Hindi = partyValues.relativeName2Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName2Hindi.split(',')[i];
		ids = "'relativeName2Hindi_" + i + "'";
		td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input id=' + "relativeName2Hindi_" + i + "" + ' name=' + "relativeName2Hindi_" + i + "" + '   value=' + "'" + relativeName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
		var panNo2 = partyValues.panNo2.split(',')[i] === undefined ? '' : partyValues.panNo2.split(',')[i];
		td7.innerHTML += '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo2_' + i + '" /><br><input id=' + "panNo2_" + i + "" + ' name=' + "panNo2_" + i + "" + '   value=' + "'" + pan2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var sex2 = partyValues.sex2.split(',')[i] === undefined ? '' : partyValues.sex2.split(',')[i];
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

		var sex2 = partyValues.sex2.split(',')[i] === undefined ? '' : partyValues.sex2.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex2_" + i + "" + ' name=' + "sex2_" + i + "" + '   value=' + "'" + sex2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var caste2 = partyValues.caste2.split(',')[i] === undefined ? '' : partyValues.caste2.split(',')[i];
		td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input id=' + "caste2_" + i + "" + ' name=' + "caste2_" + i + "" + '   value=' + "'" + caste2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var address2 = partyValues.address2.split(',')[i] === undefined ? '' : partyValues.address2.split(',')[i];
		td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address2_' + i + '" /><br><textarea id=' + "address2_" + i + "" + ' name=' + "address2_" + i + "" + '   value=' + "'" + address2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true"  rows="4">' + address2 + '</textarea >';
		var address2Hindi = partyValues.address2Hindi.split(',')[i] === undefined ? '' : partyValues.address2Hindi.split(',')[i];
		ids = "'address2Hindi_" + i + "'";
		td12.innerHTML += '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address2Hindi_" + i + "" + ' name=' + "address2Hindi_" + i + "" + '   value=' + "'" + address2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif; display:none;" required="true" rows="4" onkeypress="virtualKeyboard1(' + ids + ');">' + address2Hindi + '</textarea>';

		tr2.appendChild(td9);
		tr2.appendChild(td10);
		tr2.appendChild(td11);
		tr2.appendChild(td12);

		adhaar2 = "";
		pan2 = "";
	}


}

function closeUpdateForm() {
	document.getElementById('id02').style.display = 'none';

	try {
		var table4 = document.getElementById('updateMetaDataTable');
		var rowCount4 = table4.rows.length;
		for (var i = 13; i < rowCount4 - 1;) {
			table4.deleteRow(i);
			rowCount4--;
		}
	} catch (e) {
		alert(e);
	}

}

function updateMetaData() {
	document.getElementById('updateMetaDataButton').disabled = true;
	
	var fileId = document.forms["BalodUpdateForm"]["fileId1"].value;

	var volumeNo = document.forms["BalodUpdateForm"]["volumeNo"].value;
	var bookNo = document.forms["BalodUpdateForm"]["bookNo"].value;
	var documentNo = document.forms["BalodUpdateForm"]["documentNo"].value;
	var pageFrom = document.forms["BalodUpdateForm"]["pageFrom"].value;
	var pageTo = document.forms["BalodUpdateForm"]["pageTo"].value;
	var dateOfRegistration = document.forms["BalodUpdateForm"]["dateOfRegistration"].value;
	var documentType = document.forms["BalodUpdateForm"]["documentType"].value;
	var registrationDistrict = document.forms["BalodUpdateForm"]["registrationDistrict"].value;
	var srLocation = document.forms["BalodUpdateForm"]["srLocation"].value;
	var revenueDistrict = document.forms["BalodUpdateForm"]["revenueDistrict"].value;
	var marketValue = document.forms["BalodUpdateForm"]["marketValue"].value;
	var saleValue = document.forms["BalodUpdateForm"]["saleValue"].value;
	var stampDuty = document.forms["BalodUpdateForm"]["stampDuty"].value;
	var registrationFee = document.forms["BalodUpdateForm"]["registrationFee"].value;
	var tehsil = document.forms["BalodUpdateForm"]["tehsil"].value;
	var areaType = document.forms["BalodUpdateForm"]["areaType"].value;
	var villageName = document.forms["BalodUpdateForm"]["villageName"].value;
	var wardName = document.forms["BalodUpdateForm"]["wardName"].value;
	var villageNameHindi = document.forms["BalodUpdateForm"]["villageNameHindi"].value;
	var wardNameHindi = document.forms["BalodUpdateForm"]["wardNameHindi"].value;
	var areaName = document.forms["BalodUpdateForm"]["areaName"].value;
	var houseNo = document.forms["BalodUpdateForm"]["houseNo"].value;
	var halkaNo = document.forms["BalodUpdateForm"]["halkaNo"].value;
	var villageCode = document.forms["BalodUpdateForm"]["villageCode"].value;
	var khasraNo = document.forms["BalodUpdateForm"]["khasraNo"].value;
	var area = document.forms["BalodUpdateForm"]["area"].value;
	var areaUnit = document.forms["BalodUpdateForm"]["areaUnit"].value;

	//Merge the column

	var partyName1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["partyName1_" + i + ""].value;
		partyName1new = partyName1new + "," + party_Name;
	}
	var partyName1 = partyName1new.replace("undefined,", "");
	if (partyName1.lastIndexOf(",") === (partyName1.length - 1)) {
		partyName1 = partyName1.slice(0, -1);
	}

	var partyName2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["partyName2_" + i + ""].value;
		partyName2new = partyName2new + "," + party_Name;
	}
	var partyName2 = partyName2new.replace("undefined,", "");
	if (partyName2.lastIndexOf(",") === (partyName2.length - 1)) {
		partyName2 = partyName2.slice(0, -1);
	}


	var partyName1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["partyName1Hindi_" + i + ""].value;
		partyName1Hindinew = partyName1Hindinew + "," + party_Name;
	}
	partyName1Hindi = partyName1Hindinew.replace("undefined,", "");
	if (partyName1Hindi.lastIndexOf(",") === (partyName1Hindi.length - 1)) {
		partyName1Hindi = partyName1Hindi.slice(0, -1);
	}


	var partyName2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["partyName2Hindi_" + i + ""].value;
		partyName2Hindinew = partyName2Hindinew + "," + party_Name;
	}
	var partyName2Hindi = partyName2Hindinew.replace("undefined,", "");
	if (partyName2Hindi.lastIndexOf(",") === (partyName2Hindi.length - 1)) {
		partyName2Hindi = partyName2Hindi.slice(0, -1);
	}


	var partyType1 = document.forms["BalodUpdateForm"]["partyType1_0"].value;
	var partyType2 = document.forms["BalodUpdateForm"]["partyType2_0"].value;

	var panNo1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["panNo1_" + i + ""].value;
		var adhaar_No = document.forms["BalodUpdateForm"]["adhaarNo1_" + i + ""].value;
		panNo1new = panNo1new + "," + party_Name + "," + adhaar_No;

	}
	var panNo1 = panNo1new.replace("undefined,", "");
	while (panNo1.lastIndexOf(",") === (panNo1.length - 1)) {
		panNo1 = panNo1.slice(0, -1);
	}
	//update by ankush
	if (panNo1.indexOf(",") === 0) {
		panNo1 = panNo1.substring(1);
	}

	var panNo2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["panNo2_" + i + ""].value;
		var adhaar_No1 = document.forms["BalodUpdateForm"]["adhaar2_" + i + ""].value;
		panNo2new = panNo2new + "," + party_Name + "," + adhaar_No1;

	}
	var panNo2 = panNo2new.replace("undefined,", "");
	while (panNo2.lastIndexOf(",") === (panNo2.length - 1)) {
		panNo2 = panNo2.slice(0, -1);
	}
	//update by ankush
	if (panNo2.indexOf(",") === 0) {
		panNo2 = panNo2.substring(1);
	}

	var sex1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["sex1_" + i + ""].value;
		sex1new = sex1new + "," + party_Name;
	}
	var sex1 = sex1new.replace("undefined,", "");
	if (sex1.lastIndexOf(",") === (sex1.length - 1)) {
		sex1 = sex1.slice(0, -1);
	}


	var sex2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["sex2_" + i + ""].value;
		sex2new = sex2new + "," + party_Name;
	}
	var sex2 = sex2new.replace("undefined,", "");
	if (sex2.lastIndexOf(",") === (sex2.length - 1)) {
		sex2 = sex2.slice(0, -1);
	}


	var caste1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["caste1_" + i + ""].value;
		caste1new = caste1new + "," + party_Name;
	}
	var caste1 = caste1new.replace("undefined,", "");
	if (caste1.lastIndexOf(",") === (caste1.length - 1)) {
		caste1 = caste1.slice(0, -1);
	}


	var caste2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["caste2_" + i + ""].value;
		caste2new = caste2new + "," + party_Name;
	}
	var caste2 = caste2new.replace("undefined,", "");
	if (caste2.lastIndexOf(",") === (caste2.length - 1)) {
		caste2 = caste2.slice(0, -1);
	}


	var relativeType1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeType1_" + i + ""].value;
		relativeType1new = relativeType1new + "," + party_Name;
	}
	var relativeType1 = relativeType1new.replace("undefined,", "");
	if (relativeType1.lastIndexOf(",") === (relativeType1.length - 1)) {
		relativeType1 = relativeType1.slice(0, -1);
	}


	var relativeName1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName1_" + i + ""].value;
		relativeName1new = relativeName1new + "," + party_Name;
	}
	var relativeName1 = relativeName1new.replace("undefined,", "");
	if (relativeName1.lastIndexOf(",") === (relativeName1.length - 1)) {
		relativeName1 = relativeName1.slice(0, -1);
	}


	var relativeName1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName1Hindi_" + i + ""].value;
		relativeName1Hindinew = relativeName1Hindinew + "," + party_Name;
	}
	var relativeName1Hindi = relativeName1Hindinew.replace("undefined,", "");
	if (relativeName1Hindi.lastIndexOf(",") === (relativeName1Hindi.length - 1)) {
		relativeName1Hindi = relativeName1Hindi.slice(0, -1);
	}


	var relativeType2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeType2_" + i + ""].value;
		relativeType2new = relativeType2new + "," + party_Name;
	}
	var relativeType2 = relativeType2new.replace("undefined,", "");
	if (relativeType2.lastIndexOf(",") === (relativeType2.length - 1)) {
		relativeType2 = relativeType2.slice(0, -1);
	}


	var relativeName2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName2_" + i + ""].value;
		relativeName2new = relativeName2new + "," + party_Name;
	}
	var relativeName2 = relativeName2new.replace("undefined,", "");
	if (relativeName2.lastIndexOf(",") === (relativeName2.length - 1)) {
		relativeName2 = relativeName2.slice(0, -1);
	}


	var relativeName2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName2Hindi_" + i + ""].value;
		relativeName2Hindinew = relativeName2Hindinew + "," + party_Name;
	}
	var relativeName2Hindi = relativeName2Hindinew.replace("undefined,", "");
	if (relativeName2Hindi.lastIndexOf(",") === (relativeName2Hindi.length - 1)) {
		relativeName2Hindi = relativeName2Hindi.slice(0, -1);
	}


	var address1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address1_" + i + ""].value;
		address1new = address1new + "," + party_Name;
	}
	var address1 = address1new.replace("undefined,", "");
	if (address1.lastIndexOf(",") === (address1.length - 1)) {
		address1 = address1.slice(0, -1);
	}


	var address2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address2_" + i + ""].value;
		address2new = address2new + "," + party_Name;
	}
	var address2 = address2new.replace("undefined,", "");
	if (address2.lastIndexOf(",") === (address2.length - 1)) {
		address2 = address2.slice(0, -1);
	}


	var address1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address1Hindi_" + i + ""].value;
		address1Hindinew = address1Hindinew + "," + party_Name;
	}
	var address1Hindi = address1Hindinew.replace("undefined,", "");
	if (address1Hindi.lastIndexOf(",") === (address1Hindi.length - 1)) {
		address1Hindi = address1Hindi.slice(0, -1);
	}


	var address2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address2Hindi_" + i + ""].value;
		address2Hindinew = address2Hindinew + "," + party_Name;
	}
	var address2Hindi = address2Hindinew.replace("undefined,", "");
	if (address2Hindi.lastIndexOf(",") === (address2Hindi.length - 1)) {
		address2Hindi = address2Hindi.slice(0, -1);
	}


	var district = document.forms["BalodUpdateForm"]["district1"].value;
	var subDistrict = document.forms["BalodUpdateForm"]["subDistrict1"].value;
	var location = document.forms["BalodUpdateForm"]["fileLocation1"].value;
	var sno = document.forms["BalodUpdateForm"]["sno1"].value;
	var status = document.forms["BalodUpdateForm"]["status1"].value;
	var uploadDate = document.forms["BalodUpdateForm"]["uploadDate1"].value;
	var verifiedBy = document.forms["BalodUpdateForm"]["verifiedBy1"].value;
	var verifiedDate = document.forms["BalodUpdateForm"]["verifiedDate1"].value;
	var comments = document.forms["BalodUpdateForm"]["comments1"].value;
	var reasons = document.forms["BalodUpdateForm"]["reasons1"].value;
	var totalPage = document.forms["BalodUpdateForm"]["totalPage1"].value;
	var uploadedBy = document.forms["BalodUpdateForm"]["uploadedBy"].value;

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
		"uploadedBy": uploadedBy


	};
	var balod = JSON.stringify(balodData);
	$
		.ajax({
			type: "POST",
			url: "updateMetaData",
			contentType: "application/json",
			dataType: 'json',
			cache: false,
			data: balod,
			success: function(response) {
				document.getElementById('id02').style.display = 'none';
				document.getElementById('id01').style.display = 'none';
				document.getElementById('updateMetaDataButton').disabled = false;

				try {
					var table4 = document.getElementById('updateMetaDataTable');
					var rowCount4 = table4.rows.length;
					for (var i = 13; i < rowCount4 - 1;) {
						table4.deleteRow(i);
						rowCount4--;
					}
					
					closeUpdateForm1();
					
				} catch (e) {
				}

				setContent('You are successfully update this files.');
			},
			error: function(error) {
				console.log(error);

				document.getElementById('id02').style.display = 'none';
				document.getElementById('id01').style.display = 'none';
				try {
					var table4 = document.getElementById('updateMetaDataTable');
					var rowCount4 = table4.rows.length;
					for (var i = 13; i < rowCount4 - 1;) {
						table4.deleteRow(i);
						rowCount4--;
					}
				} catch (e) {
				}
				if (error.responseText != "MetaError") {
					setContent('You are successfully update this files.');
				}
				else
					setContent('Hindi Meta Data contain English Word');

			}

		});


}




/*create by ankush copy & paste >> for view and update */

function updateMetaData1() {
	var fileId = document.forms["BalodUpdateForm1"]["fileId1"].value;

	var volumeNo = document.forms["BalodUpdateForm1"]["volumeNo"].value;
	var bookNo = document.forms["BalodUpdateForm1"]["bookNo"].value;
	var documentNo = document.forms["BalodUpdateForm1"]["documentNo"].value;
	var pageFrom = document.forms["BalodUpdateForm1"]["pageFrom"].value;
	var pageTo = document.forms["BalodUpdateForm1"]["pageTo"].value;
	var dateOfRegistration = document.forms["BalodUpdateForm1"]["dateOfRegistration"].value;
	var documentType = document.forms["BalodUpdateForm1"]["documentType"].value;
	var registrationDistrict = document.forms["BalodUpdateForm1"]["registrationDistrict"].value;
	var srLocation = document.forms["BalodUpdateForm1"]["srLocation"].value;
	var revenueDistrict = document.forms["BalodUpdateForm1"]["revenueDistrict"].value;
	var marketValue = document.forms["BalodUpdateForm1"]["marketValue"].value;
	var saleValue = document.forms["BalodUpdateForm1"]["saleValue"].value;
	var stampDuty = document.forms["BalodUpdateForm1"]["stampDuty"].value;
	var registrationFee = document.forms["BalodUpdateForm1"]["registrationFee"].value;
	var tehsil = document.forms["BalodUpdateForm1"]["tehsil"].value;
	var areaType = document.forms["BalodUpdateForm1"]["areaType"].value;
	var villageName = document.forms["BalodUpdateForm1"]["villageName"].value;
	var wardName = document.forms["BalodUpdateForm1"]["wardName"].value;
	var villageNameHindi = document.forms["BalodUpdateForm1"]["villageNameHindi"].value;
	var wardNameHindi = document.forms["BalodUpdateForm1"]["wardNameHindi"].value;
	var areaName = document.forms["BalodUpdateForm1"]["areaName"].value;
	var houseNo = document.forms["BalodUpdateForm1"]["houseNo"].value;
	var halkaNo = document.forms["BalodUpdateForm1"]["halkaNo"].value;
	var villageCode = document.forms["BalodUpdateForm1"]["villageCode"].value;
	var khasraNo = document.forms["BalodUpdateForm1"]["khasraNo"].value;
	var area = document.forms["BalodUpdateForm1"]["area"].value;
	var areaUnit = document.forms["BalodUpdateForm1"]["areaUnit"].value;

	//Merge the column
	var partyName1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["partyName1_" + i + ""].value;
		partyName1new = partyName1new + "," + party_Name;
	}
	var partyName1 = partyName1new.replace("undefined,", "");
	if (partyName1.lastIndexOf(",") === (partyName1.length - 1)) {
		partyName1 = partyName1.slice(0, -1);
	}

	var partyName2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["partyName2_" + i + ""].value;
		partyName2new = partyName2new + "," + party_Name;
	}
	var partyName2 = partyName2new.replace("undefined,", "");
	if (partyName2.lastIndexOf(",") === (partyName2.length - 1)) {
		partyName2 = partyName2.slice(0, -1);
	}


	var partyName1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["partyName1Hindi_" + i + ""].value;
		partyName1Hindinew = partyName1Hindinew + "," + party_Name;
	}
	partyName1Hindi = partyName1Hindinew.replace("undefined,", "");
	if (partyName1Hindi.lastIndexOf(",") === (partyName1Hindi.length - 1)) {
		partyName1Hindi = partyName1Hindi.slice(0, -1);
	}


	var partyName2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["partyName2Hindi_" + i + ""].value;
		partyName2Hindinew = partyName2Hindinew + "," + party_Name;
	}
	var partyName2Hindi = partyName2Hindinew.replace("undefined,", "");
	if (partyName2Hindi.lastIndexOf(",") === (partyName2Hindi.length - 1)) {
		partyName2Hindi = partyName2Hindi.slice(0, -1);
	}


	var partyType1 = document.forms["BalodUpdateForm1"]["partyType1_0"].value;
	var partyType2 = document.forms["BalodUpdateForm1"]["partyType2_0"].value;

	var panNo1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["panNo1_" + i + ""].value;
		var adhaar_No = document.forms["BalodUpdateForm1"]["adhaarNo1_" + i + ""].value;
		panNo1new = panNo1new + "," + party_Name + "," + adhaar_No;

	}
	var panNo1 = panNo1new.replace("undefined,", "");
	if (panNo1.lastIndexOf(",") === (panNo1.length - 1)) {
		panNo1 = panNo1.slice(0, -1);
	}


	var panNo2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["panNo2_" + i + ""].value;
		var adhaar_No1 = document.forms["BalodUpdateForm1"]["adhaar2_" + i + ""].value;
		panNo2new = panNo2new + "," + party_Name + "," + adhaar_No1;

	}
	var panNo2 = panNo2new.replace("undefined,", "");
	if (panNo2.lastIndexOf(",") === (panNo2.length - 1)) {
		panNo2 = panNo2.slice(0, -1);
	}


	var sex1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["sex1_" + i + ""].value;
		sex1new = sex1new + "," + party_Name;
	}
	var sex1 = sex1new.replace("undefined,", "");
	if (sex1.lastIndexOf(",") === (sex1.length - 1)) {
		sex1 = sex1.slice(0, -1);
	}


	var sex2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["sex2_" + i + ""].value;
		sex2new = sex2new + "," + party_Name;
	}
	var sex2 = sex2new.replace("undefined,", "");
	if (sex2.lastIndexOf(",") === (sex2.length - 1)) {
		sex2 = sex2.slice(0, -1);
	}


	var caste1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["caste1_" + i + ""].value;
		caste1new = caste1new + "," + party_Name;
	}
	var caste1 = caste1new.replace("undefined,", "");
	if (caste1.lastIndexOf(",") === (caste1.length - 1)) {
		caste1 = caste1.slice(0, -1);
	}


	var caste2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["caste2_" + i + ""].value;
		caste2new = caste2new + "," + party_Name;
	}
	var caste2 = caste2new.replace("undefined,", "");
	if (caste2.lastIndexOf(",") === (caste2.length - 1)) {
		caste2 = caste2.slice(0, -1);
	}


	var relativeType1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["relativeType1_" + i + ""].value;
		relativeType1new = relativeType1new + "," + party_Name;
	}
	var relativeType1 = relativeType1new.replace("undefined,", "");
	if (relativeType1.lastIndexOf(",") === (relativeType1.length - 1)) {
		relativeType1 = relativeType1.slice(0, -1);
	}


	var relativeName1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["relativeName1_" + i + ""].value;
		relativeName1new = relativeName1new + "," + party_Name;
	}
	var relativeName1 = relativeName1new.replace("undefined,", "");
	if (relativeName1.lastIndexOf(",") === (relativeName1.length - 1)) {
		relativeName1 = relativeName1.slice(0, -1);
	}


	var relativeName1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["relativeName1Hindi_" + i + ""].value;
		relativeName1Hindinew = relativeName1Hindinew + "," + party_Name;
	}
	var relativeName1Hindi = relativeName1Hindinew.replace("undefined,", "");
	if (relativeName1Hindi.lastIndexOf(",") === (relativeName1Hindi.length - 1)) {
		relativeName1Hindi = relativeName1Hindi.slice(0, -1);
	}


	var relativeType2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["relativeType2_" + i + ""].value;
		relativeType2new = relativeType2new + "," + party_Name;
	}
	var relativeType2 = relativeType2new.replace("undefined,", "");
	if (relativeType2.lastIndexOf(",") === (relativeType2.length - 1)) {
		relativeType2 = relativeType2.slice(0, -1);
	}


	var relativeName2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["relativeName2_" + i + ""].value;
		relativeName2new = relativeName2new + "," + party_Name;
	}
	var relativeName2 = relativeName2new.replace("undefined,", "");
	if (relativeName2.lastIndexOf(",") === (relativeName2.length - 1)) {
		relativeName2 = relativeName2.slice(0, -1);
	}


	var relativeName2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["relativeName2Hindi_" + i + ""].value;
		relativeName2Hindinew = relativeName2Hindinew + "," + party_Name;
	}
	var relativeName2Hindi = relativeName2Hindinew.replace("undefined,", "");
	if (relativeName2Hindi.lastIndexOf(",") === (relativeName2Hindi.length - 1)) {
		relativeName2Hindi = relativeName2Hindi.slice(0, -1);
	}


	var address1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["address1_" + i + ""].value;
		address1new = address1new + "," + party_Name;
	}
	var address1 = address1new.replace("undefined,", "");
	if (address1.lastIndexOf(",") === (address1.length - 1)) {
		address1 = address1.slice(0, -1);
	}


	var address2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["address2_" + i + ""].value;
		address2new = address2new + "," + party_Name;
	}
	var address2 = address2new.replace("undefined,", "");
	if (address2.lastIndexOf(",") === (address2.length - 1)) {
		address2 = address2.slice(0, -1);
	}


	var address1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["address1Hindi_" + i + ""].value;
		address1Hindinew = address1Hindinew + "," + party_Name;
	}
	var address1Hindi = address1Hindinew.replace("undefined,", "");
	if (address1Hindi.lastIndexOf(",") === (address1Hindi.length - 1)) {
		address1Hindi = address1Hindi.slice(0, -1);
	}


	var address2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["address2Hindi_" + i + ""].value;
		address2Hindinew = address2Hindinew + "," + party_Name;
	}
	var address2Hindi = address2Hindinew.replace("undefined,", "");
	if (address2Hindi.lastIndexOf(",") === (address2Hindi.length - 1)) {
		address2Hindi = address2Hindi.slice(0, -1);
	}


	var district = document.forms["BalodUpdateForm1"]["district1"].value;
	var subDistrict = document.forms["BalodUpdateForm1"]["subDistrict1"].value;
	var location = document.forms["BalodUpdateForm1"]["fileLocation1"].value;
	var sno = document.forms["BalodUpdateForm1"]["sno1"].value;
	var status = document.forms["BalodUpdateForm1"]["status1"].value;
	var uploadDate = document.forms["BalodUpdateForm1"]["uploadDate1"].value;
	var verifiedBy = document.forms["BalodUpdateForm1"]["verifiedBy1"].value;
	var verifiedDate = document.forms["BalodUpdateForm1"]["verifiedDate1"].value;
	var comments = document.forms["BalodUpdateForm1"]["comments1"].value;
	var reasons = document.forms["BalodUpdateForm1"]["reasons1"].value;
	var totalPage = document.forms["BalodUpdateForm1"]["totalPage1"].value;
	var uploadedBy = document.forms["BalodUpdateForm1"]["uploadedBy"].value;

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
		"uploadedBy": uploadedBy


	};
	var balod = JSON.stringify(balodData);
	$
		.ajax({
			type: "POST",
			url: "updateMetaData",
			contentType: "application/json",
			dataType: 'json',
			cache: false,
			data: balod,
			success: function(response) {
				document.getElementById('id02').style.display = 'none';
				document.getElementById('id01').style.display = 'none';

				try {
					var table4 = document.getElementById('updateMetaDataTable1');
					var rowCount4 = table4.rows.length;
					for (var i = 13; i < rowCount4 - 1;) {
						table4.deleteRow(i);
						rowCount4--;
					}
					
					closeUpdateForm1();
				} catch (e) {
					alert(e);
				}

				setContent('You are successfully update this files.');
			},
			error: function(error) {
				console.log(error);

				document.getElementById('id02').style.display = 'none';
				document.getElementById('id01').style.display = 'none';
				try {
					var table4 = document.getElementById('updateMetaDataTable1');
					var rowCount4 = table4.rows.length;
					for (var i = 13; i < rowCount4 - 1;) {
						table4.deleteRow(i);
						rowCount4--;
					}
					closeUpdateForm1();
				} catch (e) {
					alert(e);
				}
				if (error.responseText != "MetaError") {
					setContent('You are successfully update this files.');
				}
				else
					setContent('Hindi Meta Data contain English Word');

			}

		});

}

function retrieveView(){
document.getElementById('id01').style.display='none';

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

function closeUpdateForm1() {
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
	
	
	
	
	

	try {
		var table4 = document.getElementById('updateMetaDataTable1');
		var rowCount4 = table4.rows.length;
		for (var i = 13; i < rowCount4 - 1;) {
			table4.deleteRow(i);
			rowCount4--;
			closeUpdateForm();
		}
	} catch (e) {
	}
}


function increasePartyField(){
	alert("hi...");
}






