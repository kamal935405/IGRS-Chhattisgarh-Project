//hold response data
var responseData;

//hold ajax request number of request
var activeAjaxConnections = 0;

function freezeActivite() {
    setContent('Please wait approximate 3 minutes');
    if (activeAjaxConnections != 0) {
        return;
    }
    //add loader in button
    $("#freezeActiviteIcon").addClass("fa fa-refresh fa-spin");
    $("#freezeActiviteButton").prop('disabled', true);
    $.ajax({
        beforeSend: function(request) {
            activeAjaxConnections++;
        },
        url: "freezeActivite",
        success: function(response) {
            activeAjaxConnections = 0;
            setContent(response);
            $("#freezeActiviteIcon").removeClass("fa fa-refresh fa-spin");
            $("#freezeActiviteButton").prop('disabled', false);

        },
        error: function(error) {
            activeAjaxConnections = 0;
            console.log(error);
            $("#freezeActiviteIcon").removeClass("fa fa-refresh fa-spin");
            $("#freezeActiviteButton").prop('disabled', false);
        }
    });

}


function searchActivities() {
    //check first date is selected or not
    // var date1 = $('#historyDate1').val();
    // if (date1 == 'Select' || date1 == '') {
    // 	setContent("Please Select Valid 1st Date");
    // 	return;
    // }

    //check second date is selected or not
    var date2 = $('#historyDate2').val();
    if (date2 == 'Select' || date2 == '') {
        setContent("Please Select Valid Date");
        return;
    }

    var date2Month = $('#historyDate2 option:selected').html();
    // //check both data are equal
    // if (date2 == date1) {
    //     setContent("Both date's are same");
    //     return;
    // }

    //check first data never greater then to 2nd date
    // var d1 = Date.parse(date1.split('-').reverse().join('-'));
    // var d2 = Date.parse(date2.split('-').reverse().join('-'));
    // if (d1 > d2) {
    //     setContent("1st date can not be greater than 2nd date");
    //     return;
    // }
    //loader display
    document.getElementById('loaderG').style.display = 'block';

    //for count total data
    var totalUploadedFiles = 0;
    var totalUploadedPages = 0;

    //total Approved files by IGRS
    var totalAprovedFiles = 0;

    $.ajax({
        url: "activitiesHistory",
        type: "POST",
        data: {
            "date2": date2
        },
        success: function(response) {

            if (response === '' || response == null) {
                setContent("You are selected first month of freeze Record.")
                document.getElementById('loaderG').style.display = 'none';
                return;
            }
            var date1Month = response.date1Month;
            totalUploadedFiles = 0;
            totalUploadedPages = 0;
            totalAprovedFiles = 0;

            responseData = response;
            var rowCount = 1;
            var table = $('#activitiesTable').DataTable();
            table.destroy();

            //change table header
            // $(table.column(3).header()).text("Uploaded(" + date1Month + ")");
            // $(table.column(4).header()).text("Total Pages(" + date1Month + ")");
            // $(table.column(5).header()).text("Uploaded(" + date2Month + ")");
            // $(table.column(6).header()).text("Total Pages(" + date2Month + ")");

            $('#activitiesTable').DataTable({
                data: response.date1Data,
                'columns': [{
                        "mRender": function() {
                            return rowCount++;
                        }
                    },
                    { "data": "district" },
                    { "data": "subDistrict" },
                    { "data": "uploadedFile", "sTitle": "Uploaded(" + date1Month + ")", "sClass": "text-center" },
                    {
                        "data": "totalPages",
                        "sTitle": "Total Pages(" + date1Month + ")",
                        "sClass": "text-center"
                    },
                    {
                        // for new uploaded file (New)
                        "mRender": function() {
                            try {
                                var oldFile = parseInt(responseData.date1Data[rowCount - 2].uploadedFile);
                                var newFile = parseInt(responseData.date2Data[rowCount - 2].uploadedFile);
                                if (oldFile > newFile)
                                    return oldFile
                                return newFile;
                            } catch (error) {
                                return "Try Again";
                            }
                        },
                        "sTitle": "Uploaded(" + date2Month + ")",
                        "sClass": "text-center"
                    },
                    {
                        // for new total Pages (New)
                        "mRender": function() {
                            try {
                                var oldPage = parseInt(responseData.date1Data[rowCount - 2].totalPages);
                                var newPage = parseInt(responseData.date2Data[rowCount - 2].totalPages);
                                if (oldPage > newPage)
                                    return oldPage
                                return newPage;

                            } catch (error) {
                                return "Try Again";
                            }
                        },
                        "sTitle": "Total Pages(" + date2Month + ")",
                        "sClass": "text-center"
                    },
                    {
                        //for total uploadedFile
                        "mRender": function() {
                            try {
                                var date1uploadedFile = responseData.date1Data[rowCount - 2].uploadedFile;
                                var date2uploadedFile = responseData.date2Data[rowCount - 2].uploadedFile;
                                var result = date2uploadedFile - date1uploadedFile;
                                if (result <= 0)
                                    result = 0;
                                totalUploadedFiles = parseInt(totalUploadedFiles) + parseInt(result);

                                //total Approved files by IGRS

                                var date1ApproveFile = responseData.date1Data[rowCount - 2].qcIgrs;
                                var date2ApproveFile = responseData.date2Data[rowCount - 2].qcIgrs;
                                var approve = date2ApproveFile - date1ApproveFile;
                                totalAprovedFiles = parseInt(totalAprovedFiles) + parseInt(approve);


                                return result;
                            } catch (error) {
                                return "try again";
                            }

                        },
                        "sClass": "bgTd text-white text-center",
                    },
                    {
                        //for total uploaded Page
                        "mRender": function() {
                            try {

                                var date1totalPages = responseData.date1Data[rowCount - 2].totalPages;
                                var date2totalPages = responseData.date2Data[rowCount - 2].totalPages;
                                var result = date2totalPages - date1totalPages;
                                if (result <= 0)
                                    result = 0;
                                totalUploadedPages = parseInt(totalUploadedPages) + parseInt(result);

                                return result;

                            } catch (error) { return "try again" };
                        },
                        "sClass": "bgTd text-white text-center",
                    }
                ]
            });

            //set title 
            $('#texthead').html("Record of " + date2Month);
            var AprovePercentage = (totalAprovedFiles * 100) / totalUploadedFiles;

            document.getElementById('countTable').style.display = 'block';
            $('#countTableBody').html("<tr class='table-success'><td>1</td> <td>" + totalUploadedFiles + "</td><td>" + totalUploadedPages + "</td><td>" + totalAprovedFiles + "</td><td>" + AprovePercentage.toFixed(2) + "%</td> </tr>");
            document.getElementById('loaderG').style.display = 'none';
        },
        error: function(error) {
            console.log(error);
            document.getElementById('loaderG').style.display = 'none';

        }
    });
}

//show message
function setContent(content) {
    document.getElementById('authContentPara').innerHTML = content;
    document.getElementById('authModal').style.display = 'block';
}