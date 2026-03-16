//Include Method -> retreiveBalod(page) ;  retrieveFilesByLotsNo()

//update by @Ankush on 14-07-2022 
function retreiveBalod(page) {

	



	if (document.forms["BalodForm"]["fileId"].value != 'undefined')
		var fileId = document.forms["BalodForm"]["fileId"].value;
	/*var uploadedBy = document.forms["BalodForm"]["uploadedBy"].value;*/
	var uploadDate1 = document.forms["BalodForm"]["uploadDate"];
	var uploadDate = "";
	if (uploadDate1 != undefined && uploadDate1 != 'undefined')
		uploadDate = uploadDate1.value;

	var verifiedBy1 = document.forms["BalodForm"]["verifiedBy"];
	var verifiedBy = "";
	if (verifiedBy1 != undefined && verifiedBy1 != 'undefined')
		verifiedBy = verifiedBy1.value;


	//loadDate = uploadDate.split('-').reverse().join('-');*/
	//update by ankush
	var status = document.getElementById("status").value;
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
	fromDateOfReg = fromDateOfReg.split('-').reverse().join('-');
	toDateOfReg = toDateOfReg.split('-').reverse().join('-');

	if ((fromDateOfReg == "" && toDateOfReg == "")) {
		var dateOfRegistration = "";
	} else {
		var dateOfRegistration = fromDateOfReg + "#" + toDateOfReg;
	}

	// add by ankush
	var lots = document.forms["BalodForm"]["lots"];
	var lotsNo = document.forms["BalodForm"]["lots"].value;
	missinglotsNote.innerHTML = '';
	//@Update By : Preeti Rani (06-03-2023)
	/*if (page == 'verify') {
		missingFileIdDiv.innerHTML = '';
	}*/
	document.getElementById("lotsNoteDiv").style.display = 'none';

	try {
		delete_row('volumeTables', 'Add', page);
	} catch (error) { }

	if (lots.length > 1 && fileId == '' /* && uploadedBy == '' && uploadDate == '' */ && verifiedBy == '' && volumeNo == '' && bookNo == '' && documentNo == '' && pageFrom == '' &&
		pageTo == '' && dateOfRegistration == '' && documentType == '' && registrationDistrict == '' && srLocation == '' && revenueDistrict == '' && marketValue == '' &&
		saleValue == '' && stampDuty == '' && registrationFee == '' && tehsil == '' && areaType == '' && villageName == '' && wardName == '' &&
		villageNameHindi == '' && wardNameHindi == '' && areaName == '' && houseNo == '' && halkaNo == '' &&
		villageCode == '' && khasraNo == '' && area == '' && areaUnit == '' && partyName1 == '' && partyName2 == '' && partyName1Hindi == '' &&
		partyName2Hindi == '' && partyType1 == '' && partyType2 == '' && panNo1 == '' && panNo2 == '' && sex1 == '' && sex2 == '' &&
		caste1 == '' && caste2 == '' && relativeType1 == '' && relativeName1 == '' && relativeName1Hindi == '' &&
		relativeType2 == '' && relativeName2 == '' && relativeName2Hindi == '' && address1 == '' && address2 == '' && address1Hindi == '' && address2Hindi == '' &&
		fromDateOfReg == '' && toDateOfReg == '' && documentType == '' && (status == '' || status === 'A')
	) {
		if (lotsNo != '') {
			retrieveFilesByLotsNo(lotsNo, district, subDistrict, page)
		} else {
			//UpdateBy Ankush
			// Date 06-12-2022
			//create Lots Table
			createLotsTable(page, district, subDistrict);
		}
	} else if ((fromDateOfReg == "" && toDateOfReg != "") || (fromDateOfReg != "" && toDateOfReg == "")) {
		setContent('Please select both registration Date!');
		return;
	} else {
		var balodData = {
			"fileId": fileId,
			/*"uploadedBy": uploadedBy,*/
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
			"verifiedBy": verifiedBy,
			"district": district,
			"subDistrict": subDistrict,
			"page": page
		};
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
				try {
					districtRejectData = response.rejectData;
				} catch (error) { }
				response = response.districtData;
				//add by ankush for count total record for root user only
				try {
					sessionParamFromServer('params');
				} catch (error) { }

				showTableOnBothPage("allFilesTable");

				document.getElementById("loaderG").style.display = 'none'; //reload image none while data get successfully 
				if (response.length != 0) {

					if (page == 'verify') {
						createTableInVerifyPage(response);
					} else if (page == 'retrieve') {
						document.getElementById("loaderG").style.display = 'none';
						createTableInRetrievePage(response);
					}

				} else if (response.length == 0) {
					$('#recordTable').DataTable({
						data: response,
					});
					document.getElementById("loaderG").style.display = 'none';
					setContent('No Result Found!');
				}
			},
			error: function(error) {
				document.getElementById("loaderG").style.display = 'none'; //reload image none while data get successfully 
				setContent('No Result Found!');
			}
		});

	}


};



//Preeti 21-06-2022
function retrieveFilesByLotsNo(lotsNo, district, subDistrict, page) {
	districtRejectData = undefined;
	document.getElementById("loaderG").style.display = 'block';
	var status = "A";
	if (page === 'verify')
		status = 'P';
	$.ajax({
		type: 'GET',
		url: 'retrieveFilesByLotsNo?district=' + district + '&subDistrict=' + subDistrict + '&lotsNo=' + lotsNo + '&status=' + status,
		processData: false,
		'contentType': 'application/json',
		success: function(response) {
			document.getElementById("lotsNoteDiv").style.display = 'block';

			// create one note for lots information
			var totalVolumesCount = response.counts.totalVolumesCount;
			var totalFilesCount = response.counts.totalFilesCount;
			var dataQCPercentge = response.counts.dataQCPercentge;
			/*var bulkQCPercentge = response.counts.bulkQCPercentge;*/


			var msg = response.counts.msg;
			var BulkApproveButton = response.counts.BulkApproveButton;

			

            var HTML = "<tr class='table-success'><td>1</td> <td>" + lotsNo + "</td><td>" + totalVolumesCount + "</td><td>" + response.volumeDestailsList.length + " </td>  <td>" + totalFilesCount + "</td><td>" + dataQCPercentge + "%</td></tr>";
            if (msg != '-') {
                var HTML1 = "<h3 style='color:red;background:lightblue; font-weight: bold;'>" + msg + "</h3>";
                missinglotsNote.innerHTML = HTML1;
            }
            //@Preeti -> 27-Dec-2022
            //@Preeti -> 06-03-2023
          /*  if (page == 'verify') {
                var missingFileIdCount = response.counts.missingFileIdCount;
                var missingFileId = response.missingFileId;

				try {
					if (missingFileId.length > 0) {
						var HTML2 = "<table class='table table-bordered'><tr class='table-success'><th colspan=" + missingFileIdCount + ">Missing PDF:" + missingFileIdCount + "</th> </tr><tr style='background-color: #bee5eb;'><td>" + missingFileId + "</td> </tr></table>";
						//var HTML2 = "<h5>Missing PDF:" + missingFileIdCount + "</h5><p>" + missingFileId + "</p>";
						missingFileIdDiv.innerHTML = HTML2;
					}

				}
				catch (error) {
					document.getElementById("loaderG").style.display = 'none';
				}
			}*/
			//lotsNote.innerHTML = HTML;
			$('#lotsNote').html(HTML);

			document.getElementById("loaderG").style.display = 'none'; //reload image none while data get successfully 
			showTableOnBothPage("volumeTable");
			//@Update Preeti -> Client Requirement

            createVolumeTable(response.volumeDestailsList, page);
        }
    })
}


/**
 * @update @Ankush
 * @since 07-12-2022
 * @methodNote create lots table both page's
 * @param page, district, subDistrict
 */
function createLotsTable(page, district, subDistrict) {
	var j = 1;
	document.getElementById("loaderG").style.display = 'block';
	$.ajax({
		type: "GET",
		url: 'retrieveLotsNo',
		data: "district=" + district + "&subDistrict=" + subDistrict + "&page=" + page,
		success: function(response) {
			document.getElementById("loaderG").style.display = 'none';

			showTableOnBothPage("lotsTable");
			var table = $('#recordTable1').DataTable();
			table.destroy();
			$('#recordTable1').DataTable({

				data: response,
				'order': [],
				'columns': [{
					"mRender": function(data, type) {
						return j++;
					}
				}, {
					"mRender": function(data, type, full) {
						return '<a href="#" style="text-decoration: underline !important;" onclick="retrieveFilesByLotsNo(' + "'" + full.year + "'" + ',' + "'" + district + "'" + ',' + "'" + subDistrict + "'" + ',' + "'" + page + "'" + ');">' + "" + full.year + "" + '</a>';
					}
				},
				{ "data": "totalVolume" },
				{ "data": "totalFiles" },
				{ "data": "acount" },
				{ "data": "percentageIgrs" },
				]
			});

		},
		error: function(error) {
			setContent('Data Not Found!');
			document.getElementById("loaderG").style.display = 'none';
		}
	});
}



function createVolumeTable(volumeDestailsList, page) {

	var table = $('#volumeTables').DataTable();
	table.destroy();
	$('#volumetbody').html("");
	var HTML;

    try {
        for (let i = 0; i < volumeDestailsList.length; i++) {
            var num = i + 1;
            var volumeDetail = volumeDestailsList[i];
 // check wether the current user is UploadUser Or Not
            let headId = document.getElementById("headId");
            let uid = headId.getAttribute("data-value");

            let disableForUploadUser = uid.includes("UploadUser")
			//For Verify Page
             if (page === 'verify') {
				  if (disableForUploadUser === false) { HTML += "<tr id='" + volumeDetail.volumeNo + "'><td>" +num + 
                "</td> <td style='background-color:#00BFFF'>" + volumeDetail.volumeNo + 
                "</td> <td>" + volumeDetail.totalFiles +
                 "</td><td>" + volumeDetail.acount +
                  "</td> <td>" + volumeDetail.pcount +
                   "</td> <td><a  class='btn btn-sm btn-warning' style='cursor: pointer';  onclick='volumeApprove("  +'"'+volumeDetail.volumeNo + '",'  + i + "); '>Approve</a></td><td><a  class='fa fa-download mx-3' style='cursor: pointer';   onclick='volumeExport(" 
                    +'"'+volumeDetail.volumeNo + '",' 
                    + i + "); '></a></td> <td><i id='" + volumeDetail.volumeNo + "spinner' class='fa fa-spinner d-none fa-spin' style='font-size:24px'></i><span  class='fa fa-angle-down' style='cursor: pointer';  onclick='volumeTab(" + '"' + volumeDetail.volumeNo + '",' + i + "," + '"' + page + '"' + ");'></span></td> </tr>";
                     }
            else{
                HTML += "<tr id='" + volumeDetail.volumeNo + "'><td>" +num + 
                "</td> <td style='background-color:#00BFFF'>" + volumeDetail.volumeNo + 
                "</td> <td>" + volumeDetail.totalFiles +
                   "</td> <td><a  class='fa fa-download mx-3' style='cursor: pointer';   onclick='volumeExport(" 
                    +'"'+volumeDetail.volumeNo + '",' 
                    + i + "); '></a></td> <td><i id='" + volumeDetail.volumeNo + "spinner' class='fa fa-spinner d-none fa-spin' style='font-size:24px'></i><span  class='fa fa-angle-down' style='cursor: pointer';  onclick='volumeTab(" + '"' + volumeDetail.volumeNo + '",' + i + "," + '"' + page + '"' + ");'></span></td> </tr>";
            }
            } else {
                HTML += "<tr id='" + volumeDetail.volumeNo + "'><td>" + num +
                 "</td> <td>" + volumeDetail.volumeNo + "</td> <td>" + volumeDetail.totalFiles 
                 + "</td> <td><a  class='fa fa-download mx-3' style='cursor: pointer';   onclick='volumeExportRetrieve(" 
                  +'"'+volumeDetail.volumeNo + '",' 
                  + i + "); '></a></td> <td><i id='" + volumeDetail.volumeNo + "spinner' class='fa fa-spinner d-none fa-spin' style='font-size:24px'></i><span  class='fa fa-angle-down' style='cursor: pointer';  onclick='volumeTab(" +'"' + volumeDetail.volumeNo + '",' + i + "," + '"' + page + '"' + ");'></span></td> </tr>";
            }
        }
        $('#volumetbody').html(HTML);

	} catch (error) { }

    $('#volumeTables').DataTable({
        scrollY: '100vh',
        scrollCollapse: true,
        paging: false,
        searching: false,
        ordering: false,
    });
    
}





function newFunction() {
	return '"+volumeNo[i]+"';
}

//@Update Preeti -> Client Requirement
function volumeTab(volumeNo, index, page) {
	var district = document.getElementById("district1").value;
	var subDistrict = document.getElementById("subDistrict1").value;

	// @update Mitesh
   let idOfDownButton=document.getElementById(volumeNo + 'spinner');
   idOfDownButton.classList.remove('d-none');
   
	var status = "A"

	delete_row('volumeTables', 'Add', page);

	if (page === 'verify') {
		status = '';
	} else {
		status = 'A';
	}


	var balodData = {
		"volumeNo": volumeNo+"@All",
		"page": page,
		"district": district,
		"subDistrict": subDistrict,
		"status": status,
	}
	var balod = JSON.stringify(balodData);
	document.getElementById("loaderG").style.display = 'block';
	$.ajax({
		type: 'POST',
		url: 'retrieveBalod',
		processData: false,
		'contentType': 'application/json',
		data: balod,
		success: function(response) {
			//delete deed tables
			showTableOnBothPage("volumeTable");

			if (page === 'verify') {
				document.getElementById("mainInnerTableDivVerify").style.display = 'block';
				document.getElementById("mainInnerTableDivRetrieve").style.display = 'none';

			} else {
				document.getElementById("mainInnerTableDivRetrieve").style.display = 'block';
				document.getElementById("mainInnerTableDivVerify").style.display = 'none';
			}


			try {
				districtRejectData = response.rejectData;
			} catch (error) { }
			response = response.districtData;

			document.getElementById("loaderG").style.display = 'none'; //reload image none while data get successfully 
			if (response.length != 0) {
				if (page == 'verify')
					createMainInnerTableInVerifyPage(response);
				else if (page == 'retrieve')
					createMainInnerTableInRetrievePage(response);
				else {
					setContent("Something wrong ! Login Again");
					return;
				}
				//creating table
				var table = document.getElementById('volumeTables'); //Use this for when add in next line
				var rowCount = index + 2;
				var row = table.insertRow(rowCount);
				var cell = row.insertCell(0);
				row.id = volumeNo + "Add";
				var mainInnerTable;
				if (page === 'verify')
					mainInnerTable = document.getElementById('mainInnerTableVerify');
				else
					mainInnerTable = document.getElementById('mainInnerTableRetrieve');

                cell.append(mainInnerTable);
                cell.colSpan = 8;

				idOfDownButton.classList.add('d-none');

				//table properties
				if (page === 'verify') {
					$('#mainInnerTableVerify').DataTable({
						paging: false,
						ordering: false,
						info: false,
					});
				} else {
					$('#mainInnerTableRetrieve').DataTable({
						paging: false,
						ordering: false,
						info: false,
					});
				}


			} else if (response.length == 0) {
				idOfDownButton.classList.add('d-none');

				$('#mainInnerTable' + page).DataTable({
					data: response,
				});
				document.getElementById("mainInnerTableDivVerify").style.display = 'none';
				document.getElementById("mainInnerTableDivRetrieve").style.display = 'none';
				document.getElementById("loaderG").style.display = 'none';
				setContent('No Result Found!');
			}
		},
		error: function(error) {
			document.getElementById("loaderG").style.display = 'none'; //reload image none while data get successfully 
		idOfDownButton.classList.add('d-none');
			document.getElementById("mainInnerTableDivVerify").style.display = 'none';
				document.getElementById("mainInnerTableDivRetrieve").style.display = 'none';
			setContent('No Result Found!');
		}
	});
}


function delete_row(id, given_value, page) {
	var tr = $("#" + id + " tr");
	$.each(tr, function(i) {
		if ($(tr[i].id).selector.includes(given_value)) {

			//move the table code
			if (page === 'verify') {
				var mainInnerTable = document.getElementById('mainInnerTableVerify');
				var mainInnerTableDiv = document.getElementById('mainInnerTableDivVerify');
				mainInnerTableDiv.append(mainInnerTable);
				document.getElementById('mainInnerTableDivVerify').style.display = 'none';
			} else if (page == 'retrieve') {
				var mainInnerTable = document.getElementById('mainInnerTableRetrieve');
				var mainInnerTableDiv = document.getElementById('mainInnerTableDivRetrieve');
				mainInnerTableDiv.append(mainInnerTable);
				document.getElementById('mainInnerTableDivRetrieve').style.display = 'none';
			}
			$(tr[i]).remove();
		}
	});
}


function changeStatus(fileId, sno, temp, status, district, SubDist) {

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



var fileId;
var district;

function viewFile(pos, sno, right, name, district, subDistrict) {

	removeColour();
	updateFile(pos, sno, 2, district, subDistrict);
	file = pos;
	currentSno = sno;
	currentAlloteeName = name;
	document.getElementById("dateOfRegistration1").type = "text";
	if (right == 1 || right == 3) {
		var url = "viewFile?id=" + pos + "&sno=" + sno
			+ "&district=" + district + "&prFlage=null&name=" + name + "&subDistrict=" + subDistrict;
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		document.getElementById('id01').style.display = 'block';
		document.getElementById('noteDiv').innerHTML = '<p style="margin-top: 2%; font-size: 22px; font-family: cambria; text-align: center; background-color:#fff;">Opening...</p>';
		/* document.getElementById('corrDiv').innerHTML = '<p style="margin-top: 5%; font-size: 22px; font-family: cambria; text-align: center;">Opening Correspondence...</p>'; */
		try {
			request.onreadystatechange = setFile;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			console.log(e);
		}
	}
}



function report(sno, right, flage, statusBut, subDistrict) {
	document.getElementById('reportForm').submit();
}

//Pending, Approved and Rejected
function report1(sno, right, flage, statusBut, subDistrict, district, isFull) {
	window.location = "generateReports1?status=" + statusBut + "&subDistrict=" + subDistrict + "&district=" + district + "&isFull=" + isFull;
}



//update by kamal :-putting hole pdf into verify page 
function setFile() {
	if (request.readyState == 4) {
		$(fileNum).val(file);
		$(fileNumA).val(file);
		$(autoPPONo1).val(file);
		$(autoPPONo).val(file);
		var data = request.responseText.split('<@>');
		fileId = data[0];
		noteCount = data[1];
		$(notePage).val(noteCount);
		currentNote = 1;
		var div = document.getElementById("noteDiv");
		if (mobileCheck()) {
			//update by ankush on 22-06-2022
			//api-note =>view pdf in mobile view 
			var html = '';
			for (var pageCountForMobile = 1; pageCountForMobile <= noteCount; pageCountForMobile++) {
				html = html + '<object oncontextmenu="return false" style="height: 100%; width: 100%;" data="staticResources/pdfs/'
					+ file + '@' + pageCountForMobile + '.png#toolbar=0" onerror="fileNotFound();"></object>';
			}
			div.innerHTML = html;
		}
		else {
			div.innerHTML = '<object oncontextmenu="return false" style="height: 600px; width: 100%;" data="staticResources/pdfs/'
				+ file + '.pdf#toolbar=0" onerror="fileNotFound();"></object>';
		}
	}

}




function toggle1(source) {
	var checkboxes = document.querySelectorAll('input[type="checkbox"]');
	for (var i = 0; i < checkboxes.length; i++) {
		if (checkboxes[i] != source)
			checkboxes[i].checked = source.checked;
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
	//setPageList();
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
		if (mobileCheck()) {
			div.innerHTML = '<object oncontextmenu="return false" style="height: 100%; width: 100%;" data="staticResources/pdfs/'
				+ file + '@' + page + '.png#toolbar=0" onerror="fileNotFound();"></object>';


		}
		else {
			div.innerHTML = '<object oncontextmenu="return false" style="height: 600px; width: 100%;" data="staticResources/pdfs/'
				+ file + '@' + page + '.pdf#toolbar=0" onerror="fileNotFound();"></object>';
		}
	}
}

function fileNotFound() {
	document.getElementById('noteDiv').innerHTML = '<p style="font-size: 22px; text-align: center; background-color:#fff; height: 400px;">Oops! PDF can not be open</p>';

}
function mobileCheck() {
	let check = false;
	(function(a) { if (/(android|bb\d+|meego).+mobile|avantgo|bada\/|blackberry|blazer|compal|elaine|fennec|hiptop|iemobile|ip(hone|od)|iris|kindle|lge |maemo|midp|mmp|mobile.+firefox|netfront|opera m(ob|in)i|palm( os)?|phone|p(ixi|re)\/|plucker|pocket|psp|series(4|6)0|symbian|treo|up\.(browser|link)|vodafone|wap|windows ce|xda|xiino/i.test(a) || /1207|6310|6590|3gso|4thp|50[1-6]i|770s|802s|a wa|abac|ac(er|oo|s\-)|ai(ko|rn)|al(av|ca|co)|amoi|an(ex|ny|yw)|aptu|ar(ch|go)|as(te|us)|attw|au(di|\-m|r |s )|avan|be(ck|ll|nq)|bi(lb|rd)|bl(ac|az)|br(e|v)w|bumb|bw\-(n|u)|c55\/|capi|ccwa|cdm\-|cell|chtm|cldc|cmd\-|co(mp|nd)|craw|da(it|ll|ng)|dbte|dc\-s|devi|dica|dmob|do(c|p)o|ds(12|\-d)|el(49|ai)|em(l2|ul)|er(ic|k0)|esl8|ez([4-7]0|os|wa|ze)|fetc|fly(\-|_)|g1 u|g560|gene|gf\-5|g\-mo|go(\.w|od)|gr(ad|un)|haie|hcit|hd\-(m|p|t)|hei\-|hi(pt|ta)|hp( i|ip)|hs\-c|ht(c(\-| |_|a|g|p|s|t)|tp)|hu(aw|tc)|i\-(20|go|ma)|i230|iac( |\-|\/)|ibro|idea|ig01|ikom|im1k|inno|ipaq|iris|ja(t|v)a|jbro|jemu|jigs|kddi|keji|kgt( |\/)|klon|kpt |kwc\-|kyo(c|k)|le(no|xi)|lg( g|\/(k|l|u)|50|54|\-[a-w])|libw|lynx|m1\-w|m3ga|m50\/|ma(te|ui|xo)|mc(01|21|ca)|m\-cr|me(rc|ri)|mi(o8|oa|ts)|mmef|mo(01|02|bi|de|do|t(\-| |o|v)|zz)|mt(50|p1|v )|mwbp|mywa|n10[0-2]|n20[2-3]|n30(0|2)|n50(0|2|5)|n7(0(0|1)|10)|ne((c|m)\-|on|tf|wf|wg|wt)|nok(6|i)|nzph|o2im|op(ti|wv)|oran|owg1|p800|pan(a|d|t)|pdxg|pg(13|\-([1-8]|c))|phil|pire|pl(ay|uc)|pn\-2|po(ck|rt|se)|prox|psio|pt\-g|qa\-a|qc(07|12|21|32|60|\-[2-7]|i\-)|qtek|r380|r600|raks|rim9|ro(ve|zo)|s55\/|sa(ge|ma|mm|ms|ny|va)|sc(01|h\-|oo|p\-)|sdk\/|se(c(\-|0|1)|47|mc|nd|ri)|sgh\-|shar|sie(\-|m)|sk\-0|sl(45|id)|sm(al|ar|b3|it|t5)|so(ft|ny)|sp(01|h\-|v\-|v )|sy(01|mb)|t2(18|50)|t6(00|10|18)|ta(gt|lk)|tcl\-|tdg\-|tel(i|m)|tim\-|t\-mo|to(pl|sh)|ts(70|m\-|m3|m5)|tx\-9|up(\.b|g1|si)|utst|v400|v750|veri|vi(rg|te)|vk(40|5[0-3]|\-v)|vm40|voda|vulc|vx(52|53|60|61|70|80|81|83|85|98)|w3c(\-| )|webc|whit|wi(g |nc|nw)|wmlb|wonu|x700|yas\-|your|zeto|zte\-/i.test(a.substr(0, 4))) check = true; })(navigator.userAgent || navigator.vendor || window.opera);
	return check;
};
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


function closePrintWindow() {
	document.getElementById('authModalDes').style.display = 'none';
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

function setVolumeContent(content) {
	document.getElementById('authVolumeContentPara').innerHTML = content;
	document.getElementById('authVolumeModal').style.display = 'block';
}

// Client Requirment
function volumeApprove(volumeNo, index) {

 const response = confirm("This button will approve whole volume.(यह बटन संपूर्ण वॉल्यूम को स्वीकृत करेगा।)");

 if (response) {
   var district = document.getElementById("district1").value;
	var subDistrict = document.getElementById("subDistrict1").value;

	var page = "verify";

	document.getElementById("loaderG").style.display = 'block';

	fetch('bulkApproveVolumes?volumeNo=' + volumeNo + "&district=" + district + '&subDistrict=' + subDistrict)
		.then(resp => resp.blob())
		.then(blob => {
			if (blob.size == 0) {
				document.getElementById("loaderG").style.display = 'none';
				setContent('Some Files Rejected And Missing. We Are Working On It.');
				return null;
			} else {
				document.getElementById("loaderG").style.display = 'none';
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.style.display = 'none';
				a.href = url;
				// the filename you want
				a.download = volumeNo + subDistrict + 'VolumeApprove.xls';
				document.body.appendChild(a);
				a.click();
				window.URL.revokeObjectURL(url);
				setContent('Success');
				delete_row('volumeTables', 'Add', page);

				//Update Volume Table (Approved Count)
				var index= document.getElementById(volumeNo).rowIndex;
				var pendingValue=$('#volumeTables').children('tbody').children(':nth-child('+index+')').children(':nth-child(5)').text();
				var approvedValue=$('#volumeTables').children('tbody').children(':nth-child('+index+')').children(':nth-child(4)').text();
				var newApprovedValue=parseInt(pendingValue)+parseInt(approvedValue);
				$('#volumeTables').children('tbody').children(':nth-child('+index+')').children(':nth-child(4)').html(newApprovedValue);
				$('#volumeTables').children('tbody').children(':nth-child('+index+')').children(':nth-child(5)').html(0);
			}
		})
		.catch(() => {
			document.getElementById("loaderG").style.display = 'none';
			setContent('Something Wrong! ');
		});
                } 

	

}

function volumeExport(volumeNo) {
	var district = document.getElementById("district1").value;
	var subDistrict = document.getElementById("subDistrict1").value;
    let idOfSpinner=  document.getElementById(volumeNo + 'spinner');// $('#' + volumeNo + 'spinner')//.removeClass('d-none');
       idOfSpinner.classList.remove('d-none');
    
	fetch('volumeExport?volumeNo=' + volumeNo + "&district=" + district + '&subDistrict=' + subDistrict)
		.then(resp => resp.blob())
		.then(blob => {
			if (blob.size == 0) {
			idOfSpinner.classList.add('d-none');
				setContent('Some Files Rejected And Missing. We Are Working On It.');
				return null;
			} else {
				idOfSpinner.classList.add('d-none');
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.style.display = 'none';
				a.href = url;
				// the filename you want
				a.download = volumeNo + 'ExportFile.xls';
				document.body.appendChild(a);
				a.click();
				window.URL.revokeObjectURL(url);

			}
		})
		.catch(() => {
			idOfSpinner.classList.add('d-none');
			setContent('Something Wrong! ');
		});

}



function volumeExportRetrieve(volumeNo) {
	var district = document.getElementById("district1").value;
	var subDistrict = document.getElementById("subDistrict1").value;

     $('#' + volumeNo + 'spinner').removeClass('d-none');
	fetch('volumeExportRetrieve?volumeNo=' + volumeNo + "&district=" + district + '&subDistrict=' + subDistrict)
		.then(resp => resp.blob())
		.then(blob => {
			if (blob.size == 0) {
				$('#' + volumeNo + 'spinner').addClass('d-none');
				setContent('Some Files Rejected And Missing. We Are Working On It.');
				return null;
			} else {
				$('#' + volumeNo + 'spinner').addClass('d-none');
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.style.display = 'none';
				a.href = url;
				// the filename you want
				a.download = volumeNo + 'ExportFile.xls';
				document.body.appendChild(a);
				a.click();
				window.URL.revokeObjectURL(url);

			}
		})
		.catch(() => {
			$('#' + volumeNo + 'spinner').addClass('d-none');
			setContent('Something Wrong! ');
		});

}


function volumeTableDataExport(status, subDistrict, district,page) {
	document.getElementById("loaderVolumeTable").style.display = 'block';
	fetch('volumeTableDataExport?status=' + status + "&district=" + district + '&subDistrict=' + subDistrict +"&page="+page)
		.then(resp => resp.blob())
		.then(blob => {
			if (blob.size == 0) {
				document.getElementById("loaderVolumeTable").style.display = 'none';
				setContent('Some Files Rejected And Missing. We Are Working On It.');
				return null;
			} else {
				document.getElementById("loaderVolumeTable").style.display = 'none';
				const url = window.URL.createObjectURL(blob);
				const a = document.createElement('a');
				a.style.display = 'none';
				a.href = url;
				// the filename you want
				if (status === 'volumesExport')
					a.download = subDistrict + 'VolumesReport.xls';
				else if (status === 'allDeedExport')
					a.download = subDistrict + 'DeedReport.xls';
				else if (status === 'totalDataExport')
					a.download = subDistrict + 'AllDeedReport.xls';

				document.body.appendChild(a);
				a.click();
				window.URL.revokeObjectURL(url);

			}
		})
		.catch(() => {
			document.getElementById("loaderVolumeTable").style.display = 'none';
			setContent('Something Wrong! ');
		});

}



function showTableOnBothPage(tableDivId) {
	try {
		document.getElementById("lotsTable").style.display = 'none';
	} catch (error) { }
	try {
		document.getElementById("volumeTable").style.display = 'none';
	} catch (error) { }
	try {
		document.getElementById("mainInnerTableDivRetrieve").style.display = 'none';
	} catch (error) { }
	try {
		document.getElementById("mainInnerTableDivVerify").style.display = 'none';
	} catch (error) { }
	try {
		document.getElementById("allFilesTable").style.display = 'none';
	} catch (error) { }
	try {
		document.getElementById(tableDivId).style.display = 'block';
	} catch (error) { }



}


function createMainInnerTableInVerifyPage(response) {
	//for move curse
	window.scrollTo(0, document.body.scrollHeight);
	var tempRejectData;
	var deleteButton = document.getElementById("DeleteButton").value;

    var userId = $('#userId').val();
    if (userId === undefined || userId == '') {
        userId = 'sruser';
        deleteButton = '2'
    }
    var table = $('#mainInnerTableVerify').DataTable();
    table.destroy();

    if (deleteButton === '1' || userId.includes('UploadUser')) {
        //draw table for root and Upload User
        $('#mainInnerTableVerify').DataTable({
            paging: false,
            ordering: false,
            info: false,
            data: response,
            searching: false,

			'columns': [{
				"data": "fileId"
			},
			{
				"mRender": function(data, type, full) {
					tempRejectData = findRejectComment(full.fileId);
					return '<a href="#" onclick="viewFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + '); setCommentCheckBox(' + "'" + full.fileId + "'" + ');">View</a>';
				}
			},
			{
				"mRender": function(data, type, full) {
					return full.status;
				}
			},
			{
				"mRender": function(data, type, full) {
					/*for sr verifiedBy*/
					try {
					if(full.status=='A')
					{
					
						if(userId.includes('UploadUser') && (full.verifiedBy.toUpperCase().includes("NEEL") || full.verifiedBy.toUpperCase().includes("ROOT")) )
						{
							return "<a id='verifiedBySr"+full.fileId+"'>-</a>";
						}
						else
						{
					
						return "<a id='verifiedBySr"+full.fileId+"'>"+ full.verifiedBy+"</a>";
						}
					}
					else if(full.status=='R')
					{
											return "<a id='verifiedBySr"+full.fileId+"'>"+ tempRejectData.verifiedBy+"</a>";
					
					}
					else
						return "<a id='verifiedBySr"+full.fileId+"'>-</a>";

					
					} catch (error) {
						return '-';
					}

				}

			},
			{
				"mRender": function(data, type, full) {
					/*for sr verifiedDate*/
					try {
					
					if(full.status=='A')
					{
					if(userId.includes('UploadUser') && (full.verifiedBy.toUpperCase().includes("NEEL") || full.verifiedBy.toUpperCase().includes("ROOT")) )
						{
							return "<a id='verifiedBySr"+full.fileId+"'>-</a>";
						}
						else
						{
						return "<a id='verifiedDateSr"+full.fileId+"'>"+full.verifiedDate+"</a>";
						}
					}
					else if(full.status=='R')
					{
						return "<a id='verifiedDateSr"+full.fileId+"'>"+tempRejectData.verifiedDate+"</a>";
					}else
						return "<a id='verifiedDateSr"+full.fileId+"'>-</a>";
					} catch (error) {
						return '-';
					}

				}

			},
			{
				"mRender": function(data, type, full) {
					/*for sr reasons*/
					try {
						return  "<a id='rejectReasonSr"+full.fileId+"'>"+tempRejectData.reasons+"</a>";
					} catch (error) {
						return '-';
					}

				}

			},
			{
				"mRender": function(data, type, full) {
					/*for sr comments*/
					try {
						return "<a id='rejectCommentSr"+full.fileId+"'>"+tempRejectData.comments+"</a>";
					} catch (error) {
						return '-';
					}

				}

			},

			//{ "data": "verifiedBy" }, //for neel
			
			{
				"mRender": function(data, type, full) {
		
					try {
					if( full.status=='A')
					{
						return "-";	
					}
					else
						return full.verifiedBy;

					} catch (error) {
						return '-';
					}

				}

			},
			
			{ "data": "verifiedDate" }, // for neel
			{ "data": "reasons" }, // for neel
			{ "data": "comments" }, //for neel comments
			{ "data": "uploadDate" },
			{ "data": "volumeNo" },
			{ "data": "bookNo" },
			{ "data": "documentNo" },

			{ "data": "dateOfRegistration" },
			{ "data": "documentType" },
			{ "data": "registrationDistrict" },
			{ "data": "srLocation" },
			{ "data": "revenueDistrict" },
			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'A'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">A</a>';
                        } else
                            return '-';
				}
			},

			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'P'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">P</a>';
                        } else
                            return '-';
				}

			},

			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NP'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NP</a>';
                        } else
                            return '-';
				}

			},

			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NR'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NR</a>';
                        } else
                            return '-';
				}

			},
			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'R'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">R</a>';
                        } else
                            return '-';
				}

			},
			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="deleteFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">Delete File</a>-->' + full.location;
                        } else
                            return '-';
				}

			}
			]
		});


    } else {
        //drow table for client and upload
        $('#mainInnerTableVerify').DataTable({
            data: response,
            paging: false,
            ordering: false,
            info: false,
            searching: false,

			'columns': [

				{ "data": "fileId" },

				{
					"mRender": function(data, type, full) {
						tempRejectData = findRejectComment(full.fileId);

						if (full.status === 'A') {
							return '<a href="#" onclick="setContent(' + "'File Already Approved. Please search the files in Retrieve module'" + ');">View</a>';
						}
						if (full.status === 'NP') {
							return '<a href="#" onclick="setContent(' + "'File Pending By Neel Team. Please wait.'" + ');">View</a>';
						}
						if (full.status === 'NR') {
							return '<a href="#" onclick="setContent(' + "'File Rejected By Neel Team. Please wait.'" + ');">View</a>';
						}
						if (full.status === 'R') {
							return '<a href="#" onclick="setContent(' + "'File Rejected By you. Please wait.'" + ');">View</a>';
						}
						
						if (full.status === 'P' && full.page == 'NL') {
							return '<a href="#" onclick="viewFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + '); setCommentCheckBox(' + "'" + full.fileId + "'" + ');">View</a>';
						}
						 else
							return '<a href="#" onclick="setContent(' + "'File Pending By Neel Team. Please wait.'" + ');">View</a>';
					}
				},

				{
					"mRender": function(data, type, full) {
						if (full.status === 'A') {
							return 'Approved';
						}
						if (full.status === 'NP') {
							return 'Working';
						}
						if (full.status === 'NR') {
							return 'Working';
						}
						if (full.status === 'R') {
							return 'Rejected';
						}
						if (full.status === 'P'  && full.page === 'NL') {
							return 'Pending';
						} 
						
						 else
							return 'Working';
					}
				},
				{
					"mRender": function(data, type, full) {
						/*for sr verifiedBy*/
						try {
							if (full.status === 'A') {
								var v = full.verifiedBy;
                                if (v == 'NEEL' || v == 'root' || (v.includes('Bulk') && v.includes('Verify')) )
									return "<a id='verifiedBySr"+full.fileId+"'>-</a>";
								return "<a id='verifiedBySr"+full.fileId+"'>"+ v+"</a>";

							}
							return "<a id='verifiedBySr"+full.fileId+"'>"+ tempRejectData.verifiedBy+"</a>";;
						} catch (error) {
							return '-';
						}

					}

				},
				{
					"mRender": function(data, type, full) {
						/*for sr verifiedDate*/
						try {
							if (full.status === 'A')
							{
							var v = full.verifiedBy;
                                if (v == 'NEEL' || v == 'root' || (v.includes('Bulk') && v.includes('Verify')) )
									return "<a id='verifiedDateSr"+full.fileId+"'>-</a>";
									else
								return "<a id='verifiedDateSr"+full.fileId+"'>"+full.verifiedDate+"</a>";
							}else
							return "<a id='verifiedDateSr"+full.fileId+"'>"+tempRejectData.verifiedDate+"</a>";
						} catch (error) {
							return '-';
						}

					}

				},
				{
					"mRender": function(data, type, full) {
						/*for sr reasons*/
						try {
						 if (full.status === 'A')
                    {
                        return "-";              
                    }
							return "<a id='rejectReasonSr"+full.fileId+"' style=''>"+ tempRejectData.reasons+"</a>";
						} catch (error) {
							return '-';
						}

					}

				},
				{
					"mRender": function(data, type, full) {
						/*for sr comments*/
						try {
						 if (full.status === 'A')
                    {
                        return "-";              
                    }
						
							return "<a id='rejectCommentSr"+full.fileId+"'>"+tempRejectData.comments+"</a>";
						} catch (error) {
							return '-';
						}

					}

				},
				{ "data": "uploadDate" },
				{ "data": "volumeNo" },
				{ "data": "bookNo" },
				{ "data": "documentNo" },
				{ "data": "dateOfRegistration" },
				{ "data": "documentType" },
				{ "data": "registrationDistrict" },
				{ "data": "srLocation" },
				{ "data": "revenueDistrict" },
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
							return '<a href="#" onclick="deleteFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">Delete File</a>-->' + full.location;
						}
					}

				}
			]
		})
	}

}

function createMainInnerTableInRetrievePage(response) {
	var deleteButton = document.getElementById("DeleteButton").value;
	var table = $('#mainInnerTableRetrieve').DataTable();
	table.destroy();

	$('#mainInnerTableRetrieve').DataTable({
		data: response,
		paging: false,
		ordering: false,
		info: false,
		searching: false,
		'columns': [{
			"mRender": function(data, type, full) {
				return '<input type="checkbox" name="snos1" value="' + full.sno +
					'">';
			}
		},
		{
			"data": "fileId"
		},
		{
			"mRender": function(data, type, full) {
				return '<a href="#" onclick="viewFileInRetreivePage(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "'PDF','SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-eye" aria-hidden="true" style="color:blue"></i><a href="#" onclick="viewFileInRetreivePage(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "'metadata','SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-pencil" aria-hidden="true" style="color:red"></i><a href="#" onclick="downloadFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "1" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-download" aria-hidden="true" style="color:green"></i><a href="#" onclick="printOut(' + "'" + full.fileId + "'" + ',' + full.sno + ',' + "1" + ',' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');"><i class="fa fa-print" aria-hidden="true" style="color:orange"></i>';
			}
		},
		{ "data": "verifiedBy" },
		{ "data": "verifiedDate" },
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
					return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'R'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">R</a>  ' + full.verifiedBy;
				}
			}
		},
		]
	});

}

/**
 * @update @Ankush
 * @since 19-01-2023
 * @methodNote find reject data For SR comment's
 * @param fileId
 */
function findRejectComment(fileId) {
	try {
		for (var i = 0; i <= districtRejectData.length; i++) {
			if (districtRejectData[i].fileId === fileId)
				return districtRejectData[i];
		}
	} catch (error) {
		return null;
	}
	return null;
}