var request, pos, fileId, noteCount, corrCount, currentNote, userLocation, currentCorr, currentSno, currentAlloteeName, printLr, sno, bankName, file, status, SubDistric, district, districtRejectData, lotNo, PageRetrieve;

$.fn.dataTable.ext.errMode = 'none';


//for common -> 21-06-2022
var tempRejectData;






function myCommentModelClose() {
	document.getElementById("myCommentModal").style.display = "none";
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
					if (response.department[0].dateOfRegistration != null) {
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
        if (PageRetrieve === 'retrieve') {
		var partyType1 = partyValues.partyType1.split(',')[0] === undefined ? '' : partyValues.partyType1.split(',')[0];
		td1.innerHTML += '<label style="color:#567080;">Party Type:</label><br><input id=' + "partyType1_" + i + "" + ' name=' + "partyType1_" + i + "" + '  value=' + "'" + partyType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var partyName1 = partyValues.partyName1.split(',')[i] === undefined ? '' : partyValues.partyName1.split(',')[i];
            td2.innerHTML += '<label style="color:#567080;">Party Name:</label><br><input id=' + "partyName1_" + i + "" + ' name=' + "partyName1_" + i + "" + '   value=' + "'" + partyName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		var partyName1Hindi = partyValues.partyName1Hindi.split(',')[i] === undefined ? '' : partyValues.partyName1Hindi.split(',')[i];
		ids = "'partyName1Hindi_" + i + "'";
		td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input id=' + "partyName1Hindi_" + i + "" + ' name=' + "partyName1Hindi_" + i + "" + '   value=' + "'" + partyName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';

		var relativeType1 = getLastValueFromArray(partyValues.relativeType1.split(','), i);
		//var relativeType1 = partyValues.relativeType1.split(',')[i] === undefined ? '' : partyValues.relativeType1.split(',')[i];
		td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType1_' + i + '" /><br><input id=' + "relativeType1_" + i + "" + ' name=' + "relativeType1_" + i + "" + '   value=' + "'" + relativeType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        } else {
            var partyType1 = partyValues.partyType1.split(',')[0] === undefined ? '' : partyValues.partyType1.split(',')[0];
            td1.innerHTML += '<label style="color:#567080;">Party Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyType1_' + i + '"  onclick="changeTheColorField()"   /><br><input id=' + "partyType1_" + i + "" + ' name=' + "partyType1_" + i + "" + '  value=' + "'" + partyType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var partyName1 = partyValues.partyName1.split(',')[i] === undefined ? '' : partyValues.partyName1.split(',')[i];
            td2.innerHTML += '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName1_' + i + '"  onclick="changeTheColorField()"   /><br><input id=' + "partyName1_" + i + "" + ' name=' + "partyName1_" + i + "" + '   value=' + "'" + partyName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var partyName1Hindi = partyValues.partyName1Hindi.split(',')[i] === undefined ? '' : partyValues.partyName1Hindi.split(',')[i];
            ids = "'partyName1Hindi_" + i + "'";
            td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName1Hindi_' + i + '"  onclick="changeTheColorField()"/><br><input id=' + "partyName1Hindi_" + i + "" + ' name=' + "partyName1Hindi_" + i + "" + '   value=' + "'" + partyName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';

            var relativeType1 = getLastValueFromArray(partyValues.relativeType1.split(','), i);
            //var relativeType1 = partyValues.relativeType1.split(',')[i] === undefined ? '' : partyValues.relativeType1.split(',')[i];
            td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType1_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeType1_" + i + "" + ' name=' + "relativeType1_" + i + "" + '   value=' + "'" + relativeType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        }
        tr.appendChild(td1);
		tr.appendChild(td2);
		tr.appendChild(td3);
		tr.appendChild(td4).style.display = "none";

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

        if (PageRetrieve === 'retrieve') {
		//var relativeName1 = partyValues.relativeName1.split(',')[i] === undefined ? '' : partyValues.relativeName1.split(',')[i];
		var relativeName1 = getLastValueFromArray(partyValues.relativeName1.split(','), i);
            td5.innerHTML += '<label style="color:#567080;">Relative Name:  </label><br><input id=' + "relativeName1_" + i + "" + ' name=' + "relativeName1_" + i + "" + '  value=' + "'" + relativeName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

            var relativeName1Hindi = getLastValueFromArray(partyValues.relativeName1Hindi.split(','), i);
            //var relativeName1Hindi = partyValues.relativeName1Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName1Hindi.split(',')[i];
            ids = "'relativeName1Hindi_" + i + "'";
            td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input id=' + "relativeName1Hindi_" + i + "" + ' name=' + "relativeName1Hindi_" + i + "" + '   value=' + "'" + relativeName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
        } else {
            //var relativeName1 = partyValues.relativeName1.split(',')[i] === undefined ? '' : partyValues.relativeName1.split(',')[i];
            var relativeName1 = getLastValueFromArray(partyValues.relativeName1.split(','), i);
            td5.innerHTML += '<label style="color:#567080;">Relative Name:  <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName1_' + i + '"  onclick="changeTheColorField()" /> </label><br><input id=' + "relativeName1_" + i + "" + ' name=' + "relativeName1_" + i + "" + '  value=' + "'" + relativeName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

            var relativeName1Hindi = getLastValueFromArray(partyValues.relativeName1Hindi.split(','), i);
            //var relativeName1Hindi = partyValues.relativeName1Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName1Hindi.split(',')[i];
            ids = "'relativeName1Hindi_" + i + "'";
            td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi): <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName1Hindi_' + i + '"  onclick="changeTheColorField()" /> </label><br><input id=' + "relativeName1Hindi_" + i + "" + ' name=' + "relativeName1Hindi_" + i + "" + '   value=' + "'" + relativeName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
        }
        //devloped by rakesh 

		// var regExp = /[a-zA-Z]/g;




		//panNo logic
		var panNo1 = partyValues.panNo1.split(',')[i] === undefined ? '' : partyValues.panNo1.split(',')[i];

		var pan1 = "";
		var adhaar1 = "";
		 var regex = /[A-Za-z]/;
		if (regex.test(panNo1.toUpperCase()))
			pan1 = panNo1;
		else
			adhaar1 = panNo1;



        //
        pan1 = pan1.replace("@", "NA");
        adhaar1 = adhaar1.replace("@", "NA");
        if (PageRetrieve === 'retrieve') {
            td7.innerHTML += '<label style="color:#567080;">Pan No:</label><br><input id=' + "panNo1_" + i + "" + ' name=' + "panNo1_" + i + "" + '   value=' + "'" + pan1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><br><input id=' + "adhaarNo1_" + i + "" + ' name=' + "adhaarNo1_" + i + "" + '   value=' + "'" + adhaar1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        } else {
            td7.innerHTML += '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo1_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "panNo1_" + i + "" + ' name=' + "panNo1_" + i + "" + '   value=' + "'" + pan1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="adhaarNo1_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "adhaarNo1_" + i + "" + ' name=' + "adhaarNo1_" + i + "" + '   value=' + "'" + adhaar1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        }
        //@Updated : Preeti, 26-12-2022
        var sex1 = getLastValueFromArray(partyValues.sex1.split(','), i);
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


		var sex1 = getLastValueFromArray(partyValues.sex1.split(','), i);
		//var sex1 = partyValues.sex1.split(',')[i] === undefined ? '' : partyValues.sex1.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex1_" + i + "" + ' name=' + "sex1_" + i + "" + '   value=' + "'" + sex1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

		var caste1 = getLastValueFromArray(partyValues.caste1.split(','), i);
		//var caste1 = partyValues.caste1.split(',')[i] === undefined ? '' : partyValues.caste1.split(',')[i];
		td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input id=' + "caste1_" + i + "" + ' name=' + "caste1_" + i + "" + '   value=' + "'" + caste1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

		var address1 = getLastValueFromArray(partyValues.address1.split(','), i);
		//var address1 = partyValues.address1.split(',')[i] === undefined ? '' : partyValues.address1.split(',')[i];

		td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address1_' + i + '" /><br><textarea id=' + "address1_" + i + "" + ' name=' + "address1_" + i + "" + '   value=' + "'" + address1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true" rows="4"  autocomplete="off" >' + address1 + '</textarea>';

		var address1Hindi = partyValues.address1Hindi.split(',')[i] === undefined ? '' : partyValues.address1Hindi.split(',')[i];
		ids = "'address1Hindi_" + i + "'";
		td12.innerHTML += '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address1Hindi_" + i + "" + ' name=' + "address1Hindi_" + i + "" + '   value=' + "'" + address1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif; display:none ;" required="true"  rows="4" onkeypress="virtualKeyboard1(' + ids + ');">' + address1Hindi + '</textarea>';


		tr2.appendChild(td9).style.display = "none";;
		tr2.appendChild(td10).style.display = "none";;
		tr2.appendChild(td11).style.display = "none";;
		tr2.appendChild(td12).style.display = "none";;
		pan1 = "";
		adhaar1 = "";


	}

    //add by ankush
    //21-04-2023
    addNewParty1(table, partyValues, count1, count1 + 5);


    var rowCount5 = table.rows.length;
    var tr13 = table.insertRow(rowCount5 - 1);
    var td13 = document.createElement('td');
    td13.innerHTML += '<b>Party 2 Details:</b> <label for="addNewParty1" class="h4 font-weight-bold" style="cursor: pointer;" onclick="incrementParty2()">+</label> <br>';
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

        if (PageRetrieve === 'retrieve') {
            var partyType2 = partyValues.partyType2.split(',')[0] === undefined ? '' : partyValues.partyType2.split(',')[0];
            td1.innerHTML += '<label style="color:#567080;">Party Type:</label><br><input id=' + "partyType2_" + i + "" + ' name=' + "partyType2_" + i + "" + '   value=' + "'" + partyType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var partyName2 = partyValues.partyName2.split(',')[i] === undefined ? '' : partyValues.partyName2.split(',')[i];
            td2.innerHTML += '<label style="color:#567080;">Party Name:</label><br><input id=' + "partyName2_" + i + "" + ' name=' + "partyName2_" + i + "" + '   value=' + "'" + partyName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var partyName2Hindi = partyValues.partyName2Hindi.split(',')[i] === undefined ? '' : partyValues.partyName2Hindi.split(',')[i];
            ids = "'partyName2Hindi_" + i + "'";
            td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><br><input id=' + "partyName2Hindi_" + i + "" + ' name=' + "partyName2Hindi_" + i + "" + '   value=' + "'" + partyName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
            var relativeType2 = getLastValueFromArray(partyValues.relativeType2.split(','), i);
            //var relativeType2 = partyValues.relativeType2.split(',')[i] === undefined ? '' : partyValues.relativeType2.split(',')[i];
            td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><br><input id=' + "relativeType2_" + i + "" + ' name=' + "relativeType2_" + i + "" + '   value=' + "'" + relativeType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        } else {
            var partyType2 = partyValues.partyType2.split(',')[0] === undefined ? '' : partyValues.partyType2.split(',')[0];
            td1.innerHTML += '<label style="color:#567080;">Party Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyType2_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "partyType2_" + i + "" + ' name=' + "partyType2_" + i + "" + '   value=' + "'" + partyType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var partyName2 = partyValues.partyName2.split(',')[i] === undefined ? '' : partyValues.partyName2.split(',')[i];
            td2.innerHTML += '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName2_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "partyName2_" + i + "" + ' name=' + "partyName2_" + i + "" + '   value=' + "'" + partyName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var partyName2Hindi = partyValues.partyName2Hindi.split(',')[i] === undefined ? '' : partyValues.partyName2Hindi.split(',')[i];
            ids = "'partyName2Hindi_" + i + "'";
            td3.innerHTML += '<label style="color:#567080;">Party Name (Hindi):</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName2Hindi_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "partyName2Hindi_" + i + "" + ' name=' + "partyName2Hindi_" + i + "" + '   value=' + "'" + partyName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
            var relativeType2 = getLastValueFromArray(partyValues.relativeType2.split(','), i);
            //var relativeType2 = partyValues.relativeType2.split(',')[i] === undefined ? '' : partyValues.relativeType2.split(',')[i];
            td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeType2_" + i + "" + ' name=' + "relativeType2_" + i + "" + '   value=' + "'" + relativeType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        }

		tr.appendChild(td1);

		tr.appendChild(td2);
		tr.appendChild(td3);
		tr.appendChild(td4).style.display = "none";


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
       var regex = /[A-Za-z]/;
        if (regex.test(panNo2.toUpperCase()))
            pan2 = panNo2;
        else
            adhaar2 = panNo2;


        if (PageRetrieve === 'retrieve') {
            var relativeName2 = getLastValueFromArray(partyValues.relativeName2.split(','), i);
            //var relativeName2 = partyValues.relativeName2.split(',')[i] === undefined ? '' : partyValues.relativeName2.split(',')[i];
            td5.innerHTML += '<label style="color:#567080;">Relative Name:</label><br><input id=' + "relativeName2_" + i + "" + ' name=' + "relativeName2_" + i + "" + '   value=' + "'" + relativeName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var relativeName2Hindi = getLastValueFromArray(partyValues.relativeName2Hindi.split(','), i);
            //var relativeName2Hindi = partyValues.relativeName2Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName2Hindi.split(',')[i];
            ids = "'relativeName2Hindi_" + i + "'";
            td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><br><input id=' + "relativeName2Hindi_" + i + "" + ' name=' + "relativeName2Hindi_" + i + "" + '   value=' + "'" + relativeName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
            var panNo2 = partyValues.panNo2.split(',')[i] === undefined ? '' : partyValues.panNo2.split(',')[i];
        } else {
            var relativeName2 = getLastValueFromArray(partyValues.relativeName2.split(','), i);
            //var relativeName2 = partyValues.relativeName2.split(',')[i] === undefined ? '' : partyValues.relativeName2.split(',')[i];
            td5.innerHTML += '<label style="color:#567080;">Relative Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeName2_" + i + "" + ' name=' + "relativeName2_" + i + "" + '   value=' + "'" + relativeName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            var relativeName2Hindi = getLastValueFromArray(partyValues.relativeName2Hindi.split(','), i);
            //var relativeName2Hindi = partyValues.relativeName2Hindi.split(',')[i] === undefined ? '' : partyValues.relativeName2Hindi.split(',')[i];
            ids = "'relativeName2Hindi_" + i + "'";
            td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi):</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName2Hindi_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeName2Hindi_" + i + "" + ' name=' + "relativeName2Hindi_" + i + "" + '   value=' + "'" + relativeName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';
            var panNo2 = partyValues.panNo2.split(',')[i] === undefined ? '' : partyValues.panNo2.split(',')[i];
        }
        //
        pan2 = pan2.replace("@", "NA");
        adhaar2 = adhaar2.replace("@", "NA");

        var sex2 = getLastValueFromArray(partyValues.sex2.split(','), i);
        //var sex2 = partyValues.sex2.split(',')[i] === undefined ? '' : partyValues.sex2.split(',')[i];

        if (PageRetrieve === 'retrieve') {
            td7.innerHTML += '<label style="color:#567080;">Pan No:</label><br><input id=' + "panNo2_" + i + "" + ' name=' + "panNo2_" + i + "" + '   value=' + "'" + pan2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label>   <br><input id=' + "adhaar2_" + i + "" + ' name=' + "adhaar2_" + i + "" + '   value=' + "'" + adhaar2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        } else {
            td7.innerHTML += '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "panNo2_" + i + "" + ' name=' + "panNo2_" + i + "" + '   value=' + "'" + pan2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
            td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label>   <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="adhaar2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "adhaar2_" + i + "" + ' name=' + "adhaar2_" + i + "" + '   value=' + "'" + adhaar2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        }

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

		var sex2 = getLastValueFromArray(partyValues.sex2.split(','), i);
		//var sex2 = partyValues.sex2.split(',')[i] === undefined ? '' : partyValues.sex2.split(',')[i];
		td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex2_" + i + "" + ' name=' + "sex2_" + i + "" + '   value=' + "'" + sex2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
		//var caste2 = partyValues.caste2.split(',')[i] === undefined ? '' : partyValues.caste2.split(',')[i];
		var caste2 = getLastValueFromArray(partyValues.caste2.split(','), i)
		td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input id=' + "caste2_" + i + "" + ' name=' + "caste2_" + i + "" + '   value=' + "'" + caste2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

		var address2 = getLastValueFromArray(partyValues.address2.split(','), i);
		//var address2 = partyValues.address2.split(',')[i] === undefined ? '' : partyValues.address2.split(',')[i];

		td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address2_' + i + '" /><br><textarea id=' + "address2_" + i + "" + ' name=' + "address2_" + i + "" + '   value=' + "'" + address2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true"  rows="4">' + address2 + '</textarea >';
		var address2Hindi = partyValues.address2Hindi.split(',')[i] === undefined ? '' : partyValues.address2Hindi.split(',')[i];
		ids = "'address2Hindi_" + i + "'";
		td12.innerHTML += '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address2Hindi_" + i + "" + ' name=' + "address2Hindi_" + i + "" + '   value=' + "'" + address2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif; display:none;" required="true" rows="4" onkeypress="virtualKeyboard1(' + ids + ');">' + address2Hindi + '</textarea>';

		tr2.appendChild(td9).style.display = "none";
		tr2.appendChild(td10).style.display = "none";
		tr2.appendChild(td11).style.display = "none";
		tr2.appendChild(td12).style.display = "none";

        adhaar2 = "";
        pan2 = "";
    }


    //add by ankush
    //21-04-2023
    addNewParty2(table, partyValues, countParty2, countParty2 + 5);

    if (PageRetrieve !== 'retrieve')
        setCommentCheckBoxParty(fileId);



}



var newParty1Array = [];

function addNewParty1(table, partyValues, currentSize, newSize) {
 newParty1Array = [];
    for (var i = currentSize + 1; i <= newSize; i++) {

        //for dynamic
        var newParty1 = {
            'display': 'none',
            'tableTr': HTMLElement,
            'tableTr1': HTMLElement,
            'tableTr2': HTMLElement
        };

        rowCount = table.rows.length;
        var tr = table.insertRow(rowCount - 1);
        var td1 = document.createElement('td');
        var td2 = document.createElement('td');
        var td3 = document.createElement('td');
        var td4 = document.createElement('td');

        var ids = "";
        var partyType1 = partyValues.partyType1.split(',')[0] === undefined ? '' : partyValues.partyType1.split(',')[0];
        td1.innerHTML += '<label style="color:#567080;">Party Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyType1_' + i + '"  onclick="changeTheColorField()"   /><br><input id=' + "partyType1_" + i + "" + ' name=' + "partyType1_" + i + "" + '  value=' + "'" + partyType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var partyName1 = "";
        td2.innerHTML = '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName1_' + i + '"  onclick="changeTheColorField()"   /><br><input id=' + "partyName1_" + i + "" + ' name=' + "partyName1_" + i + "" + '   value=' + "'" + partyName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        var partyName1Hindi = "";
        ids = "'partyName1Hindi_" + i + "'";
        td3.innerHTML = '<label style="color:#567080;">Party Name (Hindi):</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName1Hindi_' + i + '"  onclick="changeTheColorField()"/><br><input id=' + "partyName1Hindi_" + i + "" + ' name=' + "partyName1Hindi_" + i + "" + '   value=' + "'" + partyName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';

        var relativeType1 = "";
        td4.innerHTML += '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType1_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeType1_" + i + "" + ' name=' + "relativeType1_" + i + "" + '   value=' + "'" + relativeType1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        tr.appendChild(td1);
        tr.appendChild(td2);
        tr.appendChild(td3);
        tr.appendChild(td4).style.display = "none";

        rowCount1 = table.rows.length;
        var tr1 = table.insertRow(rowCount1 - 1);
        var td5 = document.createElement('td');
        var td6 = document.createElement('td');
        var td7 = document.createElement('td');
        var td8 = document.createElement('td');

        //var relativeName1 = partyValues.relativeName1.split(',')[i] === undefined ? '' : partyValues.relativeName1.split(',')[i];
        var relativeName1 = "";
        td5.innerHTML += '<label style="color:#567080;">Relative Name:  <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName1_' + i + '"  onclick="changeTheColorField()" /> </label><br><input id=' + "relativeName1_" + i + "" + ' name=' + "relativeName1_" + i + "" + '  value=' + "'" + relativeName1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var relativeName1Hindi = "";
        ids = "'relativeName1Hindi_" + i + "'";
        td6.innerHTML += '<label style="color:#567080;">Relative Name (Hindi): <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName1Hindi_' + i + '"  onclick="changeTheColorField()" /> </label><br><input id=' + "relativeName1Hindi_" + i + "" + ' name=' + "relativeName1Hindi_" + i + "" + '   value=' + "'" + relativeName1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';

        var pan1 = "";
        td7.innerHTML += '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo1_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "panNo1_" + i + "" + ' name=' + "panNo1_" + i + "" + '   value=' + "'" + pan1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var adhaar1 = "";
        td8.innerHTML += '<label style="color:#567080;">Adhaar No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="adhaarNo1_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "adhaarNo1_" + i + "" + ' name=' + "adhaarNo1_" + i + "" + '   value=' + "'" + adhaar1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';


        tr1.appendChild(td5);
        tr1.appendChild(td6);
        tr1.appendChild(td7);
        tr1.appendChild(td8);

        rowCount2 = table.rows.length;
        var tr2 = table.insertRow(rowCount2 - 1);
        var td9 = document.createElement('td');
        var td10 = document.createElement('td');
        var td11 = document.createElement('td');
        var td12 = document.createElement('td');

        var sex1 = "NA";
        td9.innerHTML += '<label style="color:#567080;">Sex:</label><br><input id=' + "sex1_" + i + "" + ' name=' + "sex1_" + i + "" + '   value=' + "'" + sex1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var caste1 = "NA";
        td10.innerHTML += '<label style="color:#567080;">Caste:</label><br><input id=' + "caste1_" + i + "" + ' name=' + "caste1_" + i + "" + '   value=' + "'" + caste1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var address1 = ""
        td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address1_' + i + '" /><br><textarea id=' + "address1_" + i + "" + ' name=' + "address1_" + i + "" + '   value=' + "'" + address1 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true" rows="4"  autocomplete="off" >' + address1 + '</textarea>';

        ids = "'address1Hindi_" + i + "'";
        var address1Hindi = "ना";
        td12.innerHTML += '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address1Hindi_" + i + "" + ' name=' + "address1Hindi_" + i + "" + '   value=' + "'" + address1Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif; display:none ;" required="true"  rows="4" onkeypress="virtualKeyboard1(' + ids + ');">' + address1Hindi + '</textarea>';


        tr2.appendChild(td9).style.display = "none";
        tr2.appendChild(td10).style.display = "none";
        tr2.appendChild(td11).style.display = "none";
        tr2.appendChild(td12).style.display = "none";

        //hide data
        tr.style.display = "none";
        tr1.style.display = "none";
        tr2.style.display = "none";

        newParty1.tableTr = tr;
        newParty1.tableTr1 = tr1;
        newParty1.tableTr2 = tr2;

        newParty1Array.push(newParty1);
    } //loop end
}

var newParty2Array = [];

function addNewParty2(table, partyValues, currentSize, newSize) {
 newParty2Array = [];
    for (var i = currentSize + 1; i <= newSize; i++) {

        //for dynamic
        var newParty2 = {
            'display': 'none',
            'tableTr': HTMLElement,
            'tableTr1': HTMLElement,
            'tableTr2': HTMLElement
        };

        var rowCount4 = table.rows.length;
        var tr = table.insertRow(rowCount4 - 1);

        var td1 = document.createElement('td');
        var td2 = document.createElement('td');
        var td3 = document.createElement('td');
        var td4 = document.createElement('td');

        var partyType2 = partyValues.partyType2.split(',')[0] === undefined ? '' : partyValues.partyType2.split(',')[0];
        td1.innerHTML = '<label style="color:#567080;">Party Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyType2_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "partyType2_" + i + "" + ' name=' + "partyType2_" + i + "" + '   value=' + "'" + partyType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var partyName2 = "";
        td2.innerHTML = '<label style="color:#567080;">Party Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName2_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "partyName2_" + i + "" + ' name=' + "partyName2_" + i + "" + '   value=' + "'" + partyName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var partyName2Hindi = "";
        ids = "'partyName2Hindi_" + i + "'";
        td3.innerHTML = '<label style="color:#567080;">Party Name (Hindi):</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="partyName2Hindi_' + i + '" onclick="changeTheColorField()" /><br><input id=' + "partyName2Hindi_" + i + "" + ' name=' + "partyName2Hindi_" + i + "" + '   value=' + "'" + partyName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';

        var relativeType2 = "NA";
        td4.innerHTML = '<label style="color:#567080;">Relative Type:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeType2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeType2_" + i + "" + ' name=' + "relativeType2_" + i + "" + '   value=' + "'" + relativeType2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        tr.appendChild(td1);

        tr.appendChild(td2);
        tr.appendChild(td3);
        tr.appendChild(td4).style.display = "none";

        rowCount1 = table.rows.length;
        var tr1 = table.insertRow(rowCount1 - 1);
        var td5 = document.createElement('td');
        var td6 = document.createElement('td');
        var td7 = document.createElement('td');
        var td8 = document.createElement('td');

        var relativeName2 = "";
        td5.innerHTML = '<label style="color:#567080;">Relative Name:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeName2_" + i + "" + ' name=' + "relativeName2_" + i + "" + '   value=' + "'" + relativeName2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var relativeName2Hindi = "";
        ids = "'relativeName2Hindi_" + i + "'";
        td6.innerHTML = '<label style="color:#567080;">Relative Name (Hindi):</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="relativeName2Hindi_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "relativeName2Hindi_" + i + "" + ' name=' + "relativeName2Hindi_" + i + "" + '   value=' + "'" + relativeName2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true" onkeypress="virtualKeyboard1(' + ids + ');"/>';

        var pan2 = "";
        var adhaar2 = "";
        td7.innerHTML = '<label style="color:#567080;">Pan No:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="panNo2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "panNo2_" + i + "" + ' name=' + "panNo2_" + i + "" + '   value=' + "'" + pan2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';
        td8.innerHTML = '<label style="color:#567080;">Adhaar No:</label>   <input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="adhaar2_' + i + '" onclick="changeTheColorField()"/><br><input id=' + "adhaar2_" + i + "" + ' name=' + "adhaar2_" + i + "" + '   value=' + "'" + adhaar2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        tr1.appendChild(td5);
        tr1.appendChild(td6);
        tr1.appendChild(td7);
        tr1.appendChild(td8);

        rowCount2 = table.rows.length;
        var tr2 = table.insertRow(rowCount2 - 1);
        var td9 = document.createElement('td');
        var td10 = document.createElement('td');
        var td11 = document.createElement('td');
        var td12 = document.createElement('td');

        var sex2 = "NA";
        td9.innerHTML = '<label style="color:#567080;">Sex:</label><br><input id=' + "sex2_" + i + "" + ' name=' + "sex2_" + i + "" + '   value=' + "'" + sex2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var caste2 = "NA";
        td10.innerHTML = '<label style="color:#567080;">Caste:</label><br><input id=' + "caste2_" + i + "" + ' name=' + "caste2_" + i + "" + '   value=' + "'" + caste2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;height: 30px;" required="true"/>';

        var address2 = "";
        td11.innerHTML += '<label style="color:#567080;">Address:</label><input type="checkbox" name="rejectCheckbox" style="width: 25px !important;" value="address2_' + i + '" /><br><textarea id=' + "address2_" + i + "" + ' name=' + "address2_" + i + "" + '   value=' + "'" + address2 + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif;" required="true"  rows="4">' + address2 + '</textarea >';

        var address2Hindi = "ना";
        ids = "'address2Hindi_" + i + "'";
        td12.innerHTML = '<label style="color:#567080; display:none">Address (Hindi):</label><br><textarea id=' + "address2Hindi_" + i + "" + ' name=' + "address2Hindi_" + i + "" + '   value=' + "'" + address2Hindi + "'" + ' style="padding: 2px;border-radius: 3px;border: 1px solid #ddd;background: transparent;margin-bottom: 10px;font: 12px Arial, Helvetica,sans-serif; display:none;" required="true" rows="4" onkeypress="virtualKeyboard1(' + ids + ');">' + address2Hindi + '</textarea>';

        tr2.appendChild(td9).style.display = "none";
        tr2.appendChild(td10).style.display = "none";
        tr2.appendChild(td11).style.display = "none";
        tr2.appendChild(td12).style.display = "none";


        //hide data
        tr.style.display = "none";
        tr1.style.display = "none";
        tr2.style.display = "none";

        newParty2.tableTr = tr;
        newParty2.tableTr1 = tr1;
        newParty2.tableTr2 = tr2;

        newParty2Array.push(newParty2);
    }



}


function incrementParty1() {

    for (var i = 0; i < newParty1Array.length; i++) {
        var newParty1 = newParty1Array[i];

        if (newParty1.display === 'none') {
            newParty1.tableTr.style.display = '';
            newParty1.tableTr1.style.display = '';
            newParty1.tableTr2.style.display = '';
            newParty1.display = 'block';
            count1++;
            return true;
        }
    }
}

function incrementParty2() {
    for (var i = 0; i < newParty2Array.length; i++) {
        var newParty2 = newParty2Array[i];

        if (newParty2.display === 'none') {
            newParty2.tableTr.style.display = '';
            newParty2.tableTr1.style.display = '';
            newParty2.tableTr2.style.display = '';
            newParty2.display = 'block';
            countParty2++;
            return true;
        }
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
	var partyName1Hindi = partyName1Hindinew.replace("undefined,", "");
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
		panNo1new = panNo1new + party_Name + "," + adhaar_No + ";";

	}
	var panNo1 = panNo1new.replace("undefined,", "");
	panNo1 = removeExtraComma(panNo1);

	var panNo2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["panNo2_" + i + ""].value;
		var adhaar_No1 = document.forms["BalodUpdateForm"]["adhaar2_" + i + ""].value;
		panNo2new = panNo2new + party_Name + "," + adhaar_No1 + ";";

	}
	var panNo2 = panNo2new.replace("undefined,", "");
	panNo2 = removeExtraComma(panNo2)

	var sex1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["sex1_" + i + ""].value;
		sex1new = sex1new + "," + party_Name;
	}
	var sex1 = sex1new.replace("undefined,", "");
	sex1 = removeExtraComma(sex1);


	var sex2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["sex2_" + i + ""].value;
		sex2new = sex2new + "," + party_Name;
	}
	var sex2 = sex2new.replace("undefined,", "");

	sex2 = removeExtraComma(sex2);

	var caste1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["caste1_" + i + ""].value;
		caste1new = caste1new + "," + party_Name;
	}
	var caste1 = caste1new.replace("undefined,", "");
	caste1 = removeExtraComma(caste1);



	var caste2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["caste2_" + i + ""].value;
		caste2new = caste2new + "," + party_Name;
	}
	var caste2 = caste2new.replace("undefined,", "");
	caste2 = removeExtraComma(caste2);



	var relativeType1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeType1_" + i + ""].value;
		relativeType1new = relativeType1new + "," + party_Name;
	}
	var relativeType1 = relativeType1new.replace("undefined,", "");

	relativeType1 = removeExtraComma(relativeType1);



	var relativeName1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName1_" + i + ""].value;
		relativeName1new = relativeName1new + "," + party_Name;
	}
	var relativeName1 = relativeName1new.replace("undefined,", "");
	relativeName1 = removeExtraComma(relativeName1);



	var relativeName1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName1Hindi_" + i + ""].value;
		relativeName1Hindinew = relativeName1Hindinew + "," + party_Name;
	}
	var relativeName1Hindi = relativeName1Hindinew.replace("undefined,", "");

	relativeName1Hindi = removeExtraComma(relativeName1Hindi);


	var relativeType2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeType2_" + i + ""].value;
		relativeType2new = relativeType2new + "," + party_Name;
	}
	var relativeType2 = relativeType2new.replace("undefined,", "");
	relativeType2 = removeExtraComma(relativeType2);



	var relativeName2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName2_" + i + ""].value;
		relativeName2new = relativeName2new + "," + party_Name;
	}
	var relativeName2 = relativeName2new.replace("undefined,", "");
	relativeName2 = removeExtraComma(relativeName2);



	var relativeName2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["relativeName2Hindi_" + i + ""].value;
		relativeName2Hindinew = relativeName2Hindinew + "," + party_Name;
	}
	var relativeName2Hindi = relativeName2Hindinew.replace("undefined,", "");
	relativeName2Hindi = removeExtraComma(relativeName2Hindi);



	var address1new;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address1_" + i + ""].value;
		address1new = address1new + "," + party_Name;
	}
	var address1 = address1new.replace("undefined,", "");
	address1 = removeExtraComma(address1);



	var address2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address2_" + i + ""].value;
		address2new = address2new + "," + party_Name;
	}
	var address2 = address2new.replace("undefined,", "");
	address2 = removeExtraComma(address2);



	var address1Hindinew;
	for (var i = 0; i <= count1; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address1Hindi_" + i + ""].value;
		address1Hindinew = address1Hindinew + "," + party_Name;
	}
	var address1Hindi = address1Hindinew.replace("undefined,", "");
	address1Hindi = removeExtraComma(address1Hindi);



	var address2Hindinew;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm"]["address2Hindi_" + i + ""].value;
		address2Hindinew = address2Hindinew + "," + party_Name;
	}
	var address2Hindi = address2Hindinew.replace("undefined,", "");
	address2Hindi = removeExtraComma(address2Hindi);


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
	var partyName1Hindi = partyName1Hindinew.replace("undefined,", "");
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

		if (party_Name == '')
			party_Name = 'NA';
		if (adhaar_No == '')
			adhaar_No = 'NA';
		panNo1new = panNo1new + party_Name + "," + adhaar_No + ";";
	}
	var panNo1 = removeExtraComma(panNo1new);

	var panNo2new;
	for (var i = 0; i <= countParty2; i++) {
		var party_Name = document.forms["BalodUpdateForm1"]["panNo2_" + i + ""].value;
		var adhaar_No1 = document.forms["BalodUpdateForm1"]["adhaar2_" + i + ""].value;
		if (party_Name == '')
			party_Name = 'NA';
		if (adhaar_No == '')
			adhaar_No = 'NA';
		panNo2new = panNo2new + party_Name + "," + adhaar_No1 + ";";

	}
	var panNo2 = removeExtraComma(panNo2new);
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

function closeUpdateForm1() {
	document.getElementById('id01').style.display = 'none';

	try {
		$.ajax({
			type: "GET",
			url: "deleteStaticResourcesFile",
			cache: false
		});

	} catch (error) { }




	try {
		var table4 = document.getElementById('updateMetaDataTable1');
		if (table4 == null)
			table4 = document.getElementById('updateMetaDataTable');
		var rowCount4 = table4.rows.length;
		for (var i = 13; i < rowCount4 - 1;) {
			table4.deleteRow(i);
			rowCount4--;
		}
		closeUpdateForm();
	} catch (e) {
		closeUpdateForm();
	}
}

//function to convert enterd date to any format
function setCorrect(xObj, xTraget) {
	var date = new Date(xObj.value);
	var month = date.getMonth();
	var day = date.getDate();
	var year = date.getFullYear();
	if (month != 'NaN') {
		document.getElementById(xTraget).value = day + " / " + month + " / " + year;
	} else {
		if (matchEnterdDate == 1) { document.getElementById(xTraget).value = xObj.value; }
	}

}


function retreiveBalod1() {
	if ($("#hideDeedDetails").is(":hidden"))
		$("#hideDeedDetails").show()
	else
		$("#hideDeedDetails").hide()

}

function retreiveBalod2() {
	if ($("#hidePropertyDetails").is(":hidden"))
		$("#hidePropertyDetails").show()
	else
		$("#hidePropertyDetails").hide()

}

function retreiveBalod3() {
	if ($("#hideParty1Details").is(":hidden"))
		$("#hideParty1Details").show()
	else
		$("#hideParty1Details").hide()

}

function retreiveBalod4() {
	if ($("#hideParty2Details").is(":hidden"))
		$("#hideParty2Details").show()
	else
		$("#hideParty2Details").hide()

}


function removeExtraComma(value) {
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
		if (value[index] === undefined || value[index].trim() === '@' || value[index].trim() === '')
			return getLastValueFromArray(value, index - 1);
		return value[index];
	}
	catch (err) {
		return getLastValueFromArray(value, index - 1);
	}
}

function getValueForTable(value, index) {

	if (index <= 0)
		return value[0];


    if (value[index] === undefined)
        return '';

    if (index === 0 && value[index] === '')
        return '';
    if (value[index].trim() === '@')
        return getValueForTable(value, index - 1);
    return value[index];
}

//cretate by ankush on 22-07-2022
function viewFileInRetreivePage(pos, sno, right, name, district, subDistrict) {

	if (right === 'PDF') {
		$("#metadataDiv div:first-child").attr("id", "n");
		$("#pdfDiv div:first-child").attr("id", "noteDiv");
		viewFile(pos, sno, 1, name, district, subDistrict);
		document.getElementById('metadataDiv').style.display = 'none';

		document.getElementById('pdfDiv').style.display = 'block';
	}
	else {
        this.PageRetrieve = "retrieve";
		$("#pdfDiv div:first-child").attr("id", "n");
		$("#metadataDiv div:first-child").attr("id", "noteDiv");
		viewFile(pos, sno, 1, name, district, subDistrict);
		//updateFile(pos, sno, 2, district, subDistrict);
		document.getElementById('pdfDiv').style.display = 'none';
		document.getElementById('metadataDiv').style.display = 'block';
	}


}

//cretate by ankush on 05-09-2022
function sessionParamFromServer(paramName) {
	$.ajax({
		type: "GET",
		url: "sessionParam?paramName=" + paramName,
		success: function(data) {
			if (data != null && data != '')
				document.getElementById("totalRecordCount").innerHTML = '*Total Record are ' + data;
		}, error: function(error) {
		}
	});
}

function openbulkUpdateStatus() {
	document.getElementById("chooseStatus").style.display = 'block';
}

//created By Preeti on 20-10-2022
function bulkUpdateStatus() {



	//snos1
	var isChecked = $("input[type=checkbox]").is(":checked");

	var allCheckBox = document.getElementsByName('snos1');
	
	
	var checkedValue = "0";
	for (var i = 0; i < allCheckBox.length; i++) {
		if (allCheckBox[i].checked) {
			var newCheckedValue = allCheckBox[i].value;
			checkedValue = checkedValue + "," + newCheckedValue;
		}
	}
	
	if(checkedValue.length==1)
	{
	setContent("Please Check checkbox ");
	return;
	}
	
	var formData = {
		district: document.getElementById("district").value,
		subDistrict: document.getElementById("subDistrict").value,
		statusChange: $("input[type=radio][name=statusChange]:checked").val(),
		checkedValue: checkedValue,
	};

	$.ajax({
		type: "POST",
		data: formData,
		url: "bulkUpdateStatus",
		success: function(data) {
			document.getElementById("chooseStatus").style.display = 'none';
			setContent('Successfull Update.. Please refresh page..');
			console.log(data);
		}, error: function(error) {
			document.getElementById("chooseStatus").style.display = 'none';
			setContent('Something Wrong try Again..');
			console.log(error);
		}
	});

}

/**
 * @update @Ankush
 * @since 05-12-2022
 * @methodNote find reject data For SR comment's
 * @param fileId
 */
function findRejectComment(fileId) {
    try {
	for (var i = 0; i <= districtRejectData.length; i++) {
		if (districtRejectData[i].fileId === fileId)
			return districtRejectData[i];
	}
    } catch (error) {}
	return null;
}





/**
 * @update @Ankush
 * @since 07-12-2022
 * @methodNote create table in retrieve Page
 * @param balod data list
 */
function createTableInRetrievePage(response) {
	var deleteButton = document.getElementById("DeleteButton").value;
var table = $('#recordTable').DataTable();
    table.destroy();
   
	$('#recordTable').DataTable({
		data: response,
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




