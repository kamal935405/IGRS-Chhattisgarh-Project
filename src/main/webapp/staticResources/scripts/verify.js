function createTableInVerifyPage(response) {
    //for move curse
    var tempRejectData;
    var deleteButton = document.getElementById("DeleteButton").value;

    var table = $('#recordTable').DataTable();
    table.destroy();

let userId = $('#userId').val();
    if (userId === undefined || userId == '') {
        userId = 'sruser';
        deleteButton = '2'
    }

    if (deleteButton === '1' || userId.includes('UploadUser')) {
        //draw table for root
        $('#recordTable').DataTable({
            data: response,
            'columns': [
            {
				"mRender": function(data, type, full) {
					return '<input type="checkbox" name="snos1" value="' + full.sno + '">';
				}
			},
            
            
            {"data": "fileId"},
			{
				"mRender": function(data, type, full) {
					tempRejectData=findRejectComment(full.fileId);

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
					try
					{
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
						return tempRejectData.reasons;
					} catch (error) {
						return '-';
					}

				}

			},
			{
				"mRender": function(data, type, full) {
					/*for sr comments*/
					try {
						return tempRejectData.comments;
					} catch (error) {
						return '-';
					}

				}

			},

			//{ "data": "verifiedBy" }, //for neel
			{
				"mRender": function(data, type, full) {
		
					try {
					if(full.status=='A')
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
					}
					else
					return '-';
				}
			},

			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'P'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">P</a>';
					}else
					return '-';
				}

			},

			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NP'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NP</a>';
					}else
					return '-';
				}

			},

			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'NR'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">NR</a>';
					}else
					return '-';
				}

			},
			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="changeStatus(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'R'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">R</a>';
					}else
					return '-';
				}

			},



			{
				"mRender": function(data, type, full) {
					if (deleteButton === "1") {
						return '<a href="#" onclick="deleteFile(' + "'" + full.fileId + "'" + ',' + full.sno + ',1,' + "'SubDistrict'" + ',' + "'" + full.district + "'" + ',' + "'" + full.subDistrict + "'" + ');">Delete File</a>-->' + full.location;
					}else
					return '-';
				}

			}

			]

        })
    } else {
        //drow table for client
        $('#recordTable').DataTable({
            data: response,
            'columns': [
			{
				"mRender": function(data, type, full) {
					return '<input type="checkbox" name="snos1" value="' + full.sno + '">';
				}
			},
            
                { "data": "fileId" },
             
                {
                    "mRender": function(data, type, full) {
	   					tempRejectData=findRejectComment(full.fileId);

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
						} if (full.status === 'P'  && full.page === 'NL') {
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
                                    return "-";
                                return v;

                            }
                            return tempRejectData.verifiedBy;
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
                                    return "-";
                                     return full.verifiedDate;
                    }
                          
                        return tempRejectData.verifiedDate;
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
					
					
					
					
						return tempRejectData.reasons;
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
						return tempRejectData.comments;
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


function changeTheColor() {
    var rejectCheckboxs = document.getElementsByName('rejectCheckbox');

    for (var i = 0; i < rejectCheckboxs.length; i++) {

        var checkBoxValue = rejectCheckboxs[i].value;
        if (rejectCheckboxs[i].checked) {

            switch (checkBoxValue) {
                case "FileId":
                    document.getElementById("fileId1").style.background = "yellow";
                    break;

                case "VolumeNO":
                    document.getElementById("volumeNo1").style.background = "yellow";
                    break;

                case "BookNo":
                    document.getElementById("bookNo1").style.background = "yellow";
                    break;

                case "DocumentNo":
                    document.getElementById("documentNo1").style.background = "yellow";
                    break;

                case "PageFrom":
                    document.getElementById("pageFrom1").style.background = "yellow";
                    break;


                case "PageTo":
                    document.getElementById("pageTo1").style.background = "yellow";
                    break;


                case "DateOfRegistration":
                    document.getElementById("dateOfRegistration1").style.background = "yellow";
                    break;

                case "RegistrationDistrict":
                    document.getElementById("registrationDistrict1").style.background = "yellow";
                    break;

                case "SRlocation":
                    document.getElementById("srLocation1").style.background = "yellow";
                    break;

                case "RevenueDistrict":
                    document.getElementById("revenueDistrict1").style.background = "yellow";
                    break;

                case "MarketValue":
                    document.getElementById("marketValue1").style.background = "yellow";
                    break;

                case "SaleValue":
                    document.getElementById("saleValue1").style.background = "yellow";
                    break;

                case "StampDuty":
                    document.getElementById("stampDuty1").style.background = "yellow";
                    break;

                case "RegistrationFee":
                    document.getElementById("registrationFee1").style.background = "yellow";
                    break;

                case "Tehsil":
                    document.getElementById("tehsil1").style.background = "yellow";
                    break;

                case "AreaType":
                    document.getElementById("areaType1").style.background = "yellow";
                    break;


                case "VillageName":
                    document.getElementById("villageName1").style.background = "yellow";
                    break;

                case "VillageNameHindi":
                    document.getElementById("villageName1Hindi").style.background = "yellow";
                    break;

                case "WardNo/HalkaNo":
                    document.getElementById("halkaNo1").style.background = "yellow";
                    break;

                case "WardName":
                    document.getElementById("wardName1").style.background = "yellow";
                    break;

                case "WardNameHindi":
                    document.getElementById("wardName1Hindi").style.background = "yellow";
                    break;

                case "HouseNo/PlotNo":
                    document.getElementById("houseNo1").style.background = "yellow";
                    break;

                case "VillageCode":
                    document.getElementById("villageCode1").style.background = "yellow";
                    break;

                case "khasraNo":
                    document.getElementById("khasraNo1").style.background = "yellow";
                    break;

                case "DocumentType":
                    document.getElementById("documentType1").style.background = "yellow";
                    break;

            }




        } else {
            switch (checkBoxValue) {
                case "FileId":
                    document.getElementById("fileId1").style.background = "white";
                    break;

                case "VolumeNO":
                    document.getElementById("volumeNo1").style.background = "white";
                    break;

                case "BookNo":
                    document.getElementById("bookNo1").style.background = "white";
                    break;

                case "DocumentNo":
                    document.getElementById("documentNo1").style.background = "white";
                    break;

                case "PageFrom":
                    document.getElementById("pageFrom1").style.background = "white";
                    break;

                case "PageTo":
                    document.getElementById("pageTo1").style.background = "white";
                    break;

                case "DateOfRegistration":
                    document.getElementById("dateOfRegistration1").style.background = "white";
                    break;

                case "RegistrationDistrict":
                    document.getElementById("registrationDistrict1").style.background = "white";
                    break;

                case "SRlocation":
                    document.getElementById("srLocation1").style.background = "white";
                    break;

                case "RevenueDistrict":
                    document.getElementById("revenueDistrict1").style.background = "white";
                    break;

                case "MarketValue":
                    document.getElementById("marketValue1").style.background = "white";
                    break;

                case "SaleValue":
                    document.getElementById("saleValue1").style.background = "white";
                    break;

                case "StampDuty":
                    document.getElementById("stampDuty1").style.background = "white";
                    break;

                case "RegistrationFee":
                    document.getElementById("registrationFee1").style.background = "white";
                    break;

                case "Tehsil":
                    document.getElementById("tehsil1").style.background = "white";
                    break;

                case "AreaType":
                    document.getElementById("areaType1").style.background = "white";
                    break;


                case "VillageName":
                    document.getElementById("villageName1").style.background = "white";
                    break;

                case "VillageNameHindi":
                    document.getElementById("villageName1Hindi").style.background = "white";
                    break;

                case "WardNo/HalkaNo":
                    document.getElementById("halkaNo1").style.background = "white";
                    break;

                case "WardName":
                    document.getElementById("wardName1").style.background = "white";
                    break;

                case "WardNameHindi":
                    document.getElementById("wardName1Hindi").style.background = "white";
                    break;

                case "HouseNo/PlotNo":
                    document.getElementById("houseNo1").style.background = "white";
                    break;

                case "VillageCode":
                    document.getElementById("villageCode1").style.background = "white";
                    break;

                case "khasraNo":
                    document.getElementById("khasraNo1").style.background = "white";
                    break;

                case "DocumentType":
                    document.getElementById("documentType1").style.background = "white";
                    break;
            }

        }

    }

    setCommentCheckBox(fileId);
}


function changeTheColorField() {

    var rejectCheckboxs = document.getElementsByName('rejectCheckbox');
    for (var i = 0; i < rejectCheckboxs.length; i++) {
        var checkBoxValue = rejectCheckboxs[i].value;

        if (rejectCheckboxs[i].checked) {
            for (var j = 0; j < count1 + 1; j++) {
                switch (checkBoxValue) {

                    case "partyType1_" + j:
                        document.getElementById("partyType1_" + j).style.background = "yellow";
                        break;
                        
                    case "partyName1_" + j:	
                        document.getElementById("partyName1_" + j).style.background = "yellow";
                        break;

                    case "partyName1Hindi_" + j:
                        document.getElementById("partyName1Hindi_" + j).style.background = "yellow";
                        break;


                    case "relativeName1_" + j:
                        document.getElementById("relativeName1_" + j).style.background = "yellow";
                        break;

                    case "relativeName1Hindi_" + j:
                        document.getElementById("relativeName1Hindi_" + j).style.background = "yellow";
                        break;

                    case "panNo1_" + j:
                        document.getElementById("panNo1_" + j).style.background = "yellow";
                        break;

                    case "adhaarNo1_" + j:
                        document.getElementById("adhaarNo1_" + j).style.background = "yellow";
                        break;


                }

            }

            for (var k = 0; k < countParty2 + 1; k++) {
                switch (checkBoxValue) {
                    case "partyType2_" + k:
                        document.getElementById("partyType2_" + k).style.background = "yellow";
                        break;

                    case "partyName2_" + k:
                        document.getElementById("partyName2_" + k).style.background = "yellow";
                        break;

                    case "partyName2Hindi_" + k:
                        document.getElementById("partyName2Hindi_" + k).style.background = "yellow";
                        break;


                    case "relativeName2_" + k:
                        document.getElementById("relativeName2_" + k).style.background = "yellow";
                        break;

                    case "relativeName2Hindi_" + k:
                        document.getElementById("relativeName2Hindi_" + k).style.background = "yellow";
                        break;

                    case "panNo2_" + k:
                        document.getElementById("panNo2_" + k).style.background = "yellow";
                        break;

                    case "adhaar2_" + k:
                        document.getElementById("adhaar2_" + k).style.background = "yellow";
                        break;


                }

            }
        } else {
            for (var j = 0; j < count1 + 1; j++) {
                switch (checkBoxValue) {
                   
                   case "partyType1_" + j:
                        document.getElementById("partyType1_" + j).style.background = "white";
                        break;
                        
                    case "partyName1_" + j:
                        document.getElementById("partyName1_" + j).style.background = "white";
                        break;

                    case "partyName1Hindi_" + j:
                        document.getElementById("partyName1Hindi_" + j).style.background = "white";
                        break;


                    case "relativeName1_" + j:
                        document.getElementById("relativeName1_" + j).style.background = "white";
                        break;

                    case "relativeName1Hindi_" + j:
                        document.getElementById("relativeName1Hindi_" + j).style.background = "white";
                        break;

                    case "panNo1_" + j:
                        document.getElementById("panNo1_" + j).style.background = "white";
                        break;

                    case "adhaarNo1_" + j:
                        document.getElementById("adhaarNo1_" + j).style.background = "white";
                        break;


                }
            }


            for (var k = 0; k < countParty2 + 1; k++) {
                switch (checkBoxValue) {
	                
	                case "partyType2_" + k:
                        document.getElementById("partyType2_" + k).style.background = "white";
                        break;

                    case "partyName2_" + k:
                        document.getElementById("partyName2_" + k).style.background = "white";
                        break;

                    case "partyName2Hindi_" + k:
                        document.getElementById("partyName2Hindi_" + k).style.background = "white";
                        break;


                    case "relativeName2_" + k:
                        document.getElementById("relativeName2_" + k).style.background = "white";
                        break;

                    case "relativeName2Hindi_" + k:
                        document.getElementById("relativeName2Hindi_" + k).style.background = "white";
                        break;

                    case "panNo2_" + k:
                        document.getElementById("panNo2_" + k).style.background = "white";
                        break;

                    case "adhaar2_" + k:
                        document.getElementById("adhaar2_" + k).style.background = "white";
                        break;


                }


            }




        }


    }
    setCommentCheckBoxParty(fileId);
}


function puttingRejectComment() {

    var RejectData = '';
    var rejectCheckboxs = document.getElementsByName('rejectCheckbox');
    for (var i = 0; i < rejectCheckboxs.length; i++) {
        var checkBoxValue = rejectCheckboxs[i].value;
        if (rejectCheckboxs[i].checked) {
            RejectData = RejectData + checkBoxValue + ',';
        }
    }
    document.forms["RejectForm"]["comments"].value = RejectData;

}


function removeColour() {
    document.getElementById("fileId1").style.background = "white";
    document.getElementById("volumeNo1").style.background = "white";
    document.getElementById("bookNo1").style.background = "white";
    document.getElementById("documentNo1").style.background = "white";
    document.getElementById("pageFrom1").style.background = "white";
    document.getElementById("pageTo1").style.background = "white";
    document.getElementById("dateOfRegistration1").style.background = "white";
    document.getElementById("registrationDistrict1").style.background = "white";
    document.getElementById("srLocation1").style.background = "white";
    document.getElementById("revenueDistrict1").style.background = "white";
    document.getElementById("marketValue1").style.background = "white";
    document.getElementById("saleValue1").style.background = "white";
    document.getElementById("stampDuty1").style.background = "white";
    document.getElementById("registrationFee1").style.background = "white";
    document.getElementById("tehsil1").style.background = "white";
    document.getElementById("areaType1").style.background = "white";
    document.getElementById("villageName1").style.background = "white";
    document.getElementById("villageName1Hindi").style.background = "white";
    document.getElementById("halkaNo1").style.background = "white";
    document.getElementById("wardName1").style.background = "white";
    document.getElementById("wardName1Hindi").style.background = "white";
    document.getElementById("houseNo1").style.background = "white";
    document.getElementById("villageCode1").style.background = "white";
    document.getElementById("khasraNo1").style.background = "white";
    document.getElementById("documentType1").style.background = "white";
}


function setCommentCheckBox(pos) {
    fileId = pos;
    tempRejectData = findRejectComment(pos);
    if (tempRejectData.comments != '') {
        const myArray = tempRejectData.comments.split(",");

        for (var i = 0; i < myArray.length; i++) {
            switch (myArray[i]) {
                case "FileId":
                    document.getElementById("fileId1").style.background = "yellow";
                    break;

                case "VolumeNO":
                    document.getElementById("volumeNo1").style.background = "yellow";
                    break;

                case "BookNo":
                    document.getElementById("bookNo1").style.background = "yellow";
                    break;

                case "DocumentNo":
                    document.getElementById("documentNo1").style.background = "yellow";
                    break;

                case "PageFrom":
                    document.getElementById("pageFrom1").style.background = "yellow";
                    break;

                case "PageTo":
                    document.getElementById("pageTo1").style.background = "yellow";
                    break;

                case "DateOfRegistration":
                    document.getElementById("dateOfRegistration1").style.background = "yellow";
                    break;

                case "RegistrationDistrict":
                    document.getElementById("registrationDistrict1").style.background = "yellow";
                    break;

                case "SRlocation":
                    document.getElementById("srLocation1").style.background = "yellow";
                    break;

                case "RevenueDistrict":
                    document.getElementById("revenueDistrict1").style.background = "yellow";
                    break;

                case "MarketValue":
                    document.getElementById("marketValue1").style.background = "yellow";
                    break;

                case "SaleValue":
                    document.getElementById("saleValue1").style.background = "yellow";
                    break;

                case "StampDuty":
                    document.getElementById("stampDuty1").style.background = "yellow";
                    break;

                case "RegistrationFee":
                    document.getElementById("registrationFee1").style.background = "yellow";
                    break;

                case "Tehsil":
                    document.getElementById("tehsil1").style.background = "yellow";
                    break;

                case "AreaType":
                    document.getElementById("areaType1").style.background = "yellow";
                    break;


                case "VillageName":
                    document.getElementById("villageName1").style.background = "yellow";
                    break;

                case "VillageNameHindi":
                    document.getElementById("villageName1Hindi").style.background = "yellow";
                    break;

                case "WardNo/HalkaNo":
                    document.getElementById("halkaNo1").style.background = "yellow";
                    break;

                case "WardName":
                    document.getElementById("wardName1").style.background = "yellow";
                    break;

                case "WardNameHindi":
                    document.getElementById("wardName1Hindi").style.background = "yellow";
                    break;

                case "HouseNo/PlotNo":
                    document.getElementById("houseNo1").style.background = "yellow";
                    break;

                case "VillageCode":
                    document.getElementById("villageCode1").style.background = "yellow";
                    break;

                case "khasraNo":
                    document.getElementById("khasraNo1").style.background = "yellow";
                    break;

                case "DocumentType":
                    document.getElementById("documentType1").style.background = "yellow";
                    break;


            }
        }

    }
}

function setCommentCheckBoxParty(pos) {

    tempRejectData = findRejectComment(pos);
    if (tempRejectData.comments != '') {
        const myArray = tempRejectData.comments.split(",");

        for (var i = 0; i < myArray.length; i++) {
            for (var j = 0; j < count1 + 1; j++) {
                switch (myArray[i]) {
                    case "partyName1_" + j:
                        document.getElementById("partyName1_" + j).style.background = "yellow";
                        break;

                    case "partyName1Hindi_" + j:
                        document.getElementById("partyName1Hindi_" + j).style.background = "yellow";
                        break;


                    case "relativeName1_" + j:
                        document.getElementById("relativeName1_" + j).style.background = "yellow";
                        break;

                    case "relativeName1Hindi_" + j:
                        document.getElementById("relativeName1Hindi_" + j).style.background = "yellow";
                        break;

                    case "panNo1_" + j:
                        document.getElementById("panNo1_" + j).style.background = "yellow";
                        break;

                    case "adhaarNo1_" + j:
                        document.getElementById("adhaarNo1_" + j).style.background = "yellow";
                        break;
                }
            }

        }
        for (var i = 0; i < myArray.length; i++) {
            for (var k = 0; k < countParty2 + 1; k++) {
                switch (myArray[i]) {

                    case "partyName2_" + k:
                        document.getElementById("partyName2_" + k).style.background = "yellow";
                        break;

                    case "partyName2Hindi_" + k:
                        document.getElementById("partyName2Hindi_" + k).style.background = "yellow";
                        break;


                    case "relativeName2_" + k:
                        document.getElementById("relativeName2_" + k).style.background = "yellow";
                        break;

                    case "relativeName2Hindi_" + k:
                        document.getElementById("relativeName2Hindi_" + k).style.background = "yellow";
                        break;

                    case "panNo2_" + k:
                        document.getElementById("panNo2_" + k).style.background = "yellow";
                        break;

                    case "adhaar2_" + k:
                        document.getElementById("adhaar2_" + k).style.background = "yellow";
                        break;


                }


            }
        }


    }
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
		document.getElementById("statusBut").value = "";

		//remove selected 
		for (var i = 0; i < allCheckBox.length; i++) {
			isCheckBoxChecked = allCheckBox[i].checked;
			if (isCheckBoxChecked) {
				//@Updated By Preeti 25-11-2022
				$('#recordTable').DataTable().row(i).remove().draw(false);
				i = i - 1;
			}


		}
	}
	else {
		setContent('Please select records. by check checkbox');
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
    else if (comments1.length > 250  || comments1.length < 5){
		document.getElementById("loaderReject").style.display = 'none';
        alert("Please Select Checkbox For Reject");
	}
	else {
		$.ajax({
			type: "POST",
			url: "rejectFile",
			data: "fileNum=" + fileNum1 + "&comments=" + comments1 + "&reasons=" + reasons1
				+ "&userId=" + userId1 + "&type=" + type + "&district=" + district,
			success: function(response) {
				document.getElementById("loaderReject").style.display = 'none';
				document.getElementById("rejectFileSuccess").style.display = 'block';
				document.getElementById("RejectForm").reset();
				closeUpdateForm1();

                //@Update Preeti -> Client Requirement
                //@Update Mitesh -> Client Requirement 14-02-2023

                 var table = $('#mainInnerTableVerify').DataTable();



            var rootDivOfTable=document.getElementById("mainInnerTableDivVerify").style.display;

            if (table == null || table == undefined || rootDivOfTable==='none')
            
                table = $('#recordTable').DataTable({})
 

					table.rows().every(function(rowIdx, tableLoop, rowLoop) {
                    var data = this.data();
                    if (data.fileId == fileNum1) {
                         data['status'] = 'R';
                        this.data(data);
                        let rejectCommentSr = document.getElementById('rejectCommentSr' + fileNum1);
                        let rejectReasonSr = document.getElementById('rejectReasonSr' + fileNum1);
                        let verifiedByReasonSr = document.getElementById('verifiedBySr' + fileNum1);
                        let verifiedDateReasonSr = document.getElementById('verifiedDateSr' + fileNum1)
                        try {
                            verifiedDateReasonSr.textContent = response;
                            verifiedByReasonSr.textContent = userId1
                            rejectCommentSr.textContent = comments1;
                            rejectReasonSr.textContent = reasons1;

                        }
                        catch (error) {

                        }
                      



                    }

                });


				setTimeout(function() {
					document.getElementById("rejectFileSuccess").style.display = 'none';
				document.getElementById('commentForm1').style.display='none'
								document.getElementById("printConfModal").style.display = 'none';
				
				}, 3000);



			},

			error: function(error) {

				document.getElementById("loaderReject").style.display = 'none';
				document.getElementById("rejectFileError").style.display = 'block';
				//closeUpdateForm1();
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



            var rootDivOfTable=document.getElementById("mainInnerTableDivVerify").style.display;

            if (table == null || table == undefined || rootDivOfTable==='none')
            
                table = $('#recordTable').DataTable({})
 

					table.rows().every( function ( rowIdx, tableLoop, rowLoop ) {
					   var data = this.data();
					   if(data.fileId == fileNumA){
					  	  data['status'] = 'A';
					  	  					   this.data(data);
					  	  
					  	let verifiedByReasonSr = document.getElementById('verifiedBySr' + fileNumA);
					  	let verifiedDateReasonSr = document.getElementById('verifiedDateSr' + fileNumA);
					  	
					  	
					  	  try {
                            verifiedByReasonSr.textContent = userIdA;
							verifiedDateReasonSr.textContent=new Date().toJSON().slice(0, 10);
                        }
                        catch (error) {

                        }
					  	  
					   }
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
				document.getElementById("myCommentModal").style.display = "block";
				document.getElementById("comment1").innerHTML = error.responseText
					.split("/")[0];
				document.getElementById("userId1").innerHTML = error.responseText
					.split("/")[1];

			}

		});
}





function addPageSubmit() {
	document.getElementById('addPageError').style.display = 'none';
	document.getElementById("addPageSuccess").style.display = 'none';
	document.getElementById("addPageSuccess2").style.display = 'none';

	var fileNo1 = document.getElementById("autoPPONo1");
	var sno = document.getElementById("sno1");
	var district = document.getElementById("district");
	var subdistrict = document.getElementById("type");
	document.getElementById("loaderAdd").style.display = 'block';
	// Get form
	var form = $('#addPageForms')[0];

	//check page No. 
	var pageNoAdd = form['pageNoAdd'].value;
	if (pageNoAdd == undefined || pageNoAdd == '') {
		document.getElementById('addPageError').innerHTML = "<h5>Please Enter After page No.</h5>";
		document.getElementById('addPageError').style.display = 'block';
		document.getElementById("loaderAdd").style.display = 'none';
		return;
	}

	//check pdf file
	var newPage = form['newPage'].value;
	if (newPage == undefined || newPage == '') {
		document.getElementById('addPageError').innerHTML = "<h5>Please Select PDF file</h5>";
		document.getElementById('addPageError').style.display = 'block';
		document.getElementById("loaderAdd").style.display = 'none';
		return;
	}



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
	document.getElementById("deletePageError").style.display = 'none';
	document.getElementById("deletePageSuccess").style.display = 'none';

	var autoFileId = document.getElementById('autoPPONo').value;
	var pageNoDelete = document.getElementById('pageNoDelete').value;

	// update by ankush for delete page
	var totalPages = $(notePage).val();
	if (pageNoDelete == '' || pageNoDelete <= 0 || pageNoDelete > totalPages) {
		document.getElementById("deletePageError").innerHTML = '<h5>Please enter valid page No.</h5>';
		document.getElementById("deletePageError").style.display = 'block';
		return;
	}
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
				document.getElementById("deletePageError").innerHTML = '<h5>Something wrong.</h5>';

			}

		});


}


function totalBulkApprove(district, subDistrict) {
	document.getElementById("loaderG").style.display = 'block';
	
				
    
	fetch('totalBulkApprove?lotNo=' + lotNo + "&district=" + district + '&subDistrict=' + subDistrict)
		.then(resp => resp.blob())
		.then(blob => {
		
			if (blob.size == 0) {
			document.getElementById("loaderG").style.display = 'none';
				setContent('Some Files Rejected And Missing. We Are Working On It.');
				return null;
			}
			else {
				document.getElementById("loaderG").style.display = 'none';
			const url = window.URL.createObjectURL(blob);
			const a = document.createElement('a');
			a.style.display = 'none';
			a.href = url;
			// the filename you want
			a.download = lotNo+subDistrict+'BulkApprove.xls';
			document.body.appendChild(a);
			a.click();
			window.URL.revokeObjectURL(url);
			setContent('Success');
	//delting row data 
	try {
		var tableHeaderRowCount = 1;
		var table = document.getElementById('recordTable');
		var rowCount = table.rows.length;
		for (var i = tableHeaderRowCount; i < rowCount; i++) {
			table.deleteRow(tableHeaderRowCount);
		}
	}
	catch (error) {
        setContent('Something Wrong In Deleting Row Data ');
	}			
			}
		})
		.catch(() => {
			document.getElementById("loaderG").style.display = 'none';
			setContent('Something Wrong! ');
		});

	//Deleting table rows 

}




function totalBulkApproveLotsP(lotsNo, district, subDistrict) {
    document.getElementById("loaderG").style.display = 'block';
    fetch('totalBulkApprove?lotNo=' + lotsNo + "&district=" + district + '&subDistrict=' + subDistrict)
        .then(resp => resp.blob())
        .then(blob => {


            if (blob.size == 0 ) {
                document.getElementById("loaderG").style.display = 'none';
                setContent('Some Files Rejected And Missing. We Are Working On It.');
                return null;
            }
            else {

                document.getElementById("loaderG").style.display = 'none';

                const url = window.URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.style.display = 'none';
                a.href = url;
                // the filename you want
                a.download = lotsNo + subDistrict + 'BulkApprove.xls';
                document.body.appendChild(a);
                a.click();
                window.URL.revokeObjectURL(url);
                setContent('Success');

                try {
                    deleteRowFromTableAfterBulkApproveLotNo(lotsNo);
                } catch (error) { }
            }
        })
        .catch(() => {
            document.getElementById("loaderG").style.display = 'none';
            setContent('Something Wrong! ');
        });
}

function deleteRowFromTableAfterBulkApproveLotNo(lotNo) {
	var table = document.getElementById('recordTable1');
	var tableLength = table.rows.length;
	for (var i = 0; i < tableLength; i++) {
		var row = table.rows[i];
		var textLotNo = row.cells.item(0).childNodes[0].innerHTML;
		if (textLotNo === lotNo) {
			row.parentNode.removeChild(row);
			return;
		}
	}
}
