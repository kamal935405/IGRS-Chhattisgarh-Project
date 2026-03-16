var request, fileId, noteCount, corrCount, currentNote, userLocation,currentCorr, currentSno, currentAlloteeName, printLr, sno, bankName, file;

var myResponse;

/*update by ankush on 02-12-2021*/
function searchFiles() {

	document.getElementById("loaderG").style.display = 'block';

	var district = document.forms["RegisterForm"]["district"].value;
	var subDistrict = document.forms["RegisterForm"]["subDistrict"].value;

	//this line update by ankush on 02-12-2021
	var volumeNumber = document.forms["RegisterForm"]["volumeNumber"][0].value;
	var noOfDocuments = document.forms["RegisterForm"]["noOfDocuments"].value;
	var documentNumber = document.forms["RegisterForm"]["documentNumber"].value;
	var totalPages = document.forms["RegisterForm"]["totalPages"].value;
	var pageSize = document.forms["RegisterForm"]["pageSize"].value;
	var collectedFrom = document.forms["RegisterForm"]["collectedFrom"].value;
	var officialsNameCollector = document.forms["RegisterForm"]["officialsNameCollector"].value;
	var designationCollector = document.forms["RegisterForm"]["designationCollector"].value;

	var collectionDate = document.forms["RegisterForm"]["collectionDate"].value;

	var returnedTo = document.forms["RegisterForm"]["returnedTo"].value;
	var officialsNameReturner = document.forms["RegisterForm"]["officialsNameReturner"].value;
	var designationReturner = document.forms["RegisterForm"]["designationReturner"].value;
	var vendorName = document.forms["RegisterForm"]["vendorName"].value;
	var vendorDesignation = document.forms["RegisterForm"]["vendorDesignation"].value;

	var returnDate = document.forms["RegisterForm"]["returnDate"].value;
	var comments = document.forms["RegisterForm"]["comments"].value;

	if (district == "Select" && subDistrict == "Select" && volumeNumber == '' && noOfDocuments == '' && documentNumber == '' && totalPages == ''
		&& pageSize == '' && collectedFrom == '' && officialsNameCollector == '' && designationCollector == '' && collectionDate == '' && returnedTo == ''
		&& officialsNameReturner == '' && designationReturner == '' && vendorName == '' && vendorDesignation == '' && returnDate == '' && comments == ''
	) {
		setContent('Empty Parameters!');
		document.getElementById("loaderG").style.display = 'none';
	}
	else {
		var registerData = {
			"district": district,
			"subDistrict": subDistrict,
			"volumeNumber": volumeNumber,
			"noOfDocuments": noOfDocuments,
			"documentNumber": documentNumber,
			"totalPages": totalPages,
			"pageSize": pageSize,
			"collectedFrom": collectedFrom,
			"officialsNameCollector": officialsNameCollector,
			"designationCollector": designationCollector,
			"collectionDate": collectionDate.split('-').reverse().join('-'),
			"returnedTo": returnedTo,
			"officialsNameReturner": officialsNameReturner,
			"designationReturner": designationReturner,
			"vendorName": vendorName,
			"vendorDesignation": vendorDesignation,
			"returnDate": returnDate.split('-').reverse().join('-'),
			"comments": comments,

	};
       // console.log(JSON.stringify(registerData));
        var register = JSON.stringify(registerData);
        
   	$.ajax({
   		type : 'POST', 
        url: 'retrieveFile',
         processData: false,
         'contentType': 'application/json',
        data : register,
        success : function(response){
				myResponse = response;
        var table = $('#recordTable').DataTable();
          table.destroy();
         document.getElementById("loaderG").style.display = 'none';
         if(response.length != 0){
			for (var i = 0; i < response.length; i++) {
					$('#recordTable').DataTable({
						
							data: response,
							 
							'columns': [
								{
									"mRender": function(data, type, full) {
										return '<input type="checkbox" name="snos1" value="' + full.sno +
											'"/><a onclick="setDataForUpdate(' + full.sno + ');" style="cursor: pointer;"> <i class="fa fa-pencil"></i></a>';
									}
								},
								{ "data": "volumeNumber" },
								{ "data": "noOfDocuments" },
								{ "data": "documentNumber" },
								{ "data": "totalPages" },
								{ "data": "pageSize" },
								{ "data": "collectedFrom" },
								{ "data": "officialsNameCollector" },
								{ "data": "designationCollector" },
								{ "data": "collectionDate" },
								{ "data": "returnedTo" },
								{ "data": "officialsNameReturner" },
								{ "data": "designationReturner" },
								{ "data": "vendorName" },
								{ "data": "vendorDesignation" },
								{ "data": "returnDate" },
								{ "data": "comments" },
								

							]

						});
				}
				}
				else  if(response.length == 0){
				    setContent('Records is not found');
				    $('#recordTable').DataTable({
					data: response,
				});
				 }
			
        },
        error : function(error){
            alert("error"+error);
        }
    });
    
    }
	};
  
  function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
	
	function report(sno, right, flage,statusBut) {
		document.getElementById('searchReportForm').submit();
}

///create by ankush on 02-12-2021

function camelize(str) {
	return str.replace(/(?:^\w|[A-Z]|\b\w)/g, function(word, index) {
		return index === 0 ? word.toUpperCase() : word.toLowerCase();
	}).replace(/\s+/g, '');
}
function setDataForUpdate(sno) {
	for (var i = 0; i < myResponse.length; i++) {
		var mysno = myResponse[i].sno;

		if (mysno == sno) {
			document.forms["RegisterForm"]["sno"].value = myResponse[i].sno;

			/*document.forms["RegisterForm"]["district"].value = camelize(myResponse[i].district);
			document.forms["RegisterForm"]["subDistrict"].value = myResponse[i].subDistrict + "(" + camelize(myResponse[i].district) + ")";*/

			document.forms["RegisterForm"]["volumeNumber"][0].value = myResponse[i].volumeNumber;
			document.forms["RegisterForm"]["volumeNumber"][1].value = myResponse[i].volumeNumber;

			document.forms["RegisterForm"]["noOfDocuments"].value = myResponse[i].noOfDocuments;
			document.forms["RegisterForm"]["documentNumber"].value = myResponse[i].documentNumber;
			document.forms["RegisterForm"]["totalPages"].value = myResponse[i].totalPages;
			document.forms["RegisterForm"]["pageSize"].value = myResponse[i].pageSize;
			document.forms["RegisterForm"]["collectedFrom"].value = myResponse[i].collectedFrom;
			document.forms["RegisterForm"]["officialsNameCollector"].value = myResponse[i].officialsNameCollector;
			document.forms["RegisterForm"]["designationCollector"].value = myResponse[i].designationCollector;


			

var mycollectionDate =modiyDate(myResponse[i].collectionDate);
			document.forms["RegisterForm"]["collectionDate"].value = mycollectionDate;

			document.forms["RegisterForm"]["returnedTo"].value = myResponse[i].returnedTo;
			document.forms["RegisterForm"]["officialsNameReturner"].value = myResponse[i].officialsNameReturner;
			document.forms["RegisterForm"]["designationReturner"].value = myResponse[i].designationReturner;
			document.forms["RegisterForm"]["vendorName"].value = myResponse[i].vendorName;
			document.forms["RegisterForm"]["vendorDesignation"].value = myResponse[i].vendorDesignation;


var myreturnDate =modiyDate(myResponse[i].returnDate);


			document.forms["RegisterForm"]["returnDate"].value = myreturnDate;
			document.forms["RegisterForm"]["comments"].value = myResponse[i].comments;

			document.getElementById('searchButton').style.display = 'none';
			document.getElementById('updateButton').style.display = 'block';

		}

	}

}

function modiyDate(date)
{
	date=date.replaceAll("/","-");
	var arg=date.split('-');
	if(arg.length!=3)
	{
		return date;
	}
	if(arg[0].length==4)
	{
		return arg.reverse().join('-');
	}
	return arg.join('-');
	

}




function selectYearDropdown() {
		var subDistrict = document.getElementById('subDistrict').value;
		var district = document.getElementById('district').value;

		var url = "getLotsYearHelp?help=getLotsYear&key=" + district
				+ "&value=" + subDistrict;
		if (window.XMLHttpRequest)
			request = new XMLHttpRequest();
		else if (window.ActiveXObject)
			request = new ActiveXObject("Microsoft.XMLHTTP");
		try {
			request.onreadystatechange = setYear;
			request.open("GET", url, true);
			request.send();
		} catch (e) {
			alert(e);
		}
	}


	function setYear() {
		var yearMenu = document.getElementById("year");
		var options= "<option value=''>Select</option>";
		if (request.readyState == 4) {
			var val = request.responseText.split('<@>');
			for (var i = 0; i < val.length; i++)
				options = options + '<option value="'+val[i]+'">' + val[i]
						+ "</option>";
			yearMenu.innerHTML = options;
		}
	}