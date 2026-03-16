<%-- 
Document : Home 
Created on : 29 Mar, 2021, 11:55:32 AM 
Author : Preeti Rani  --%>
<script type="text/javascript "
	src="${pageContext.request.contextPath}/staticResources/scripts/Chart.js"></script>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<link
	href="https://code.jquery.com/ui/1.10.4/themes/ui-lightness/jquery-ui.css"
	rel="stylesheet">
<script src="https://code.jquery.com/ui/1.10.4/jquery-ui.js"></script>



<script>
	var request, fileId;
	$(document)
	.ready(
	function() {
		$('#recordTable').DataTable({
			"pagingType" : "full_numbers"
		});

		var totalUploadedFiles = document
				.getElementById("totalUploadedFiles");
		var tuf = totalUploadedFiles.textContent.replace(
				/(\r\n|\n|\r|\t)/gm, "")
				|| totalUploadedFiles.innerText.replace(
						/(\r\n|\n|\r|\t)/gm, "");

		var tuf1 = tuf.replace(/ /g, "");

		var allApprovedFiles = document
				.getElementById("allApprovedFiles");

		const allApprovedFileNo = allApprovedFiles.textContent
				|| allApprovedFilesNeel.innerText;

		if (allApprovedFileNo == '0') {
			document.getElementById("allApprovedFilesButton").style.display = "none";
		}
		var allRejectFiles = document
				.getElementById("allRejectFiles");
		const allRejectFilesNo = allRejectFiles.textContent
				|| allRejectFiles.innerText;
		if (allRejectFilesNo == '0') {
			document.getElementById("allRejectFilesButton").style.display = "none";
		}

		chart();
		localStorage.clear();
	});

	function getDistrictInfo() {

		window.location = "districtStatusInfo";
	}

	function getActivities(id) {
		var ar = id.split(",");
		$("#temp").removeClass("d-none")

		$.ajax("getActivitis?uid=" + ar[0] + "&userType=" + ar[2].trim()
				+ "&officeLevel=" + ar[1], // request url
		{
			success : function(data, status, xhr) {
					
				
				var rowsLength = document.getElementById("tbody").rows.length;
				if ((ar[0] == "IGRS" || ar[0] == "CHIPS" ) && rowsLength == 0) {
					for (var i = 0; i < data.length-1; i++) {

						$("#tbody").append(
								"<tr> <td>" + data[i].districtName
										+ "</td> <td>" + data[i].pdfUpload
										+ "</td> </tr>")

					}
				}
				if (ar[0].toLowerCase().includes("sruser")
						|| ar[0].toLowerCase().includes("adminsubregistrar")
						|| ar[0].toLowerCase().includes("verifyuser")|| ar[0].toLowerCase().includes("districtadmin")) {
					if(rowsLength<1){
					$("#tbody").append(
							"<tr> <td   style='color:blue'>" + data[0].districtName + "</td> <td>"
									+ data[0].pdfUpload + "</td> </tr>")
					}
				}

				if (ar[0].toLowerCase().includes("uploaduser")) {
					if(rowsLength<1){
					$("#tbody").append(
							"<tr> <td>" + data[0].districtName + "</td> <td>"
									+ data[0].fileCount + "</td> <td>"
									+ data[0].pdfUpload + "</td> <td>"
									+ data[0].totalPageCount + "</td> </tr>")
					}
				}
				if (ar[0].toLowerCase().includes("root")) {

					if(rowsLength == 0){
					for (var i = 0; i < data.length-1; i++) {
						$("#tbody").append(
								"<tr> <td>" + data[i].districtName
										+ "</td> <td>" + data[i].fileCount
										+ "</td> <td>" + data[i].pdfUpload
										+ "</td> <td>" + data[i].totalPageCount
										+ "</td> </tr>")
					}
					}
				}
				$("#temp").addClass("d-none")
			}

		});

	}
	
	function getUpdateHome(id) {
		 $("#faId").html("<i class='fa fa-refresh fa-spin' aria-hidden='true' style='color: blue;'></i>");
				$
					.ajax({
						type: "GET",
						url: "getUpdateHome",
						cache: false,
						success: function(response) {
							document.getElementById('authContentPara').innerHTML = 'Please refersh the page...';
							document.getElementById('authModal').style.display = 'block';
							
						},
						error: function(error) {
							document.getElementById('authContentPara').innerHTML = 'Please refersh the page...';
							document.getElementById('authModal').style.display = 'block';
							
						}

					});
		 $("#faId").html("<i class='fa-spin fa fa-refresh' aria-hidden='true' style='color: blue;''></i>");
		 
	}

	//add by ankush on 11-07-2022
	function setContent(content) {
		document.getElementById('authContentPara').innerHTML = content;
		document.getElementById('authModal').style.display = 'block';
	}
</script>


<!-- add by @Ankush -->
<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px;">
		<div class="modal-header"
			style="background-color: #387403; height: 88px; display: contents;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none';document.getElementById('loaderG').style.display='none';"
				style="color: #FFFFFF;">&times;</span>
			<p style="text-align: center; color: #ffffff;" class="h3"
				id="authContentPara"></p>
		</div>
	</div>
</div>


<div id="txt" class="desktopDisplay" style="display: none;">
	<jsp:include page="tiles/dashboardSubMenu.jsp" />
</div>
<div class="container" style="background: aliceblue; margin-top: 1%;">
	<marquee onmouseover="this.stop();" onmouseout="this.start();">
		<p class="text-danger font-weight-bold">Dial :-Scanning Related Query {+91 9311422542 Praveen Gupta (Scanning Department )}, Software Related Query {+91 9354057730 Kamal (IT Department)}</p>
	</marquee>
	<div class="row">
		<div class="col-lg-3 col-md-6 col-sm-12">
			<div class="card p-3 mb-2 filesCard" style="height: 98%;">
				<div class="">
					<%-- <h6 class="heading" style="color: darkred">
						Files Received From Collector<br>
					</h6>
					<div class="" style="color: darkred">
						<h3>${totalFiles}&nbspFiles</h3>
					</div> --%>
					<h6 class="heading" style="color: blue">
						Total Upload Files<br>
					</h6>
					<h4 id="totalUploadedFiles">
						<c:forEach items="${districtsData}" var="item" varStatus="status">
							<c:if test="${status.last}">
								<a href="#" class="btn" id="totalUploadedFilesA"
									onclick="getDistrictInfo();">${item.totalUploadedFiles}</a>
							</c:if>
						</c:forEach>
						${totalFiles}
						
						<c:if test="${uId eq 'root' }">
						<a onclick="getUpdateHome(this.id)"
								id="${uId},${userType},${officeLevel}" class="ml-3 mr-5"> <i
									class="fa fa-refresh" id="faId" aria-hidden="true" style="color: blue;"></i></a>
					</c:if>
					</h4>

					<div class="row" style="color: blue">
						<div class="col-lg-12 col-md-12 col-12">
							<c:if test="${not empty uploadTrakingView}">
								<a class="btn btn-success"
									href="${pageContext.request.contextPath}/uploadTracking">Upload
									Tracking &nbsp&nbsp&nbsp<i class="fa fa-upload"></i>
								</a>
							</c:if>
						</div>
						<div class="col-lg-12 col-md-12 col-6 mt-3">
							<c:if test="${not empty registerReturnForm}">
								<div class="p-2">
									<a class="btn btn-info"
										href="${pageContext.request.contextPath}/register">File
										Entry &nbsp&nbsp&nbsp<i class="fa fa-pencil"></i>
									</a>
								</div>
							</c:if>
						</div>
						<div class="col-lg-12 col-md-12 col-12 mt-3">						
							<a class="btn btn-info"
								href="${pageContext.request.contextPath}/searchFile">Volume
								Tracking &nbsp&nbsp&nbsp<i class="fa fa-eye"></i>
							</a>
						</div>

					</div>


				</div>
			</div>
			<c:if test="${not empty softwareTracking}">

				<div class="card p-3 filesCard">
					<div class="">
						<div class="">
							<div class="p-2">
								<a class="btn btn-danger"
									href="${pageContext.request.contextPath}/softwareTracking">Software
									Tracking &nbsp&nbsp&nbsp </a>
							</div>
						</div>
					</div>
				</div>
			</c:if>
		</div>
		<div class="col-lg-3 col-md-6 col-sm-12">
			<div class="card p-3 mb-2 pendingCard">

				<div class="">
					<h5 class="heading">

						<c:if test="${ not empty pendingFilesUser}">
                   		 Pending Files By NEEL :
                   		 
                   		  <a class=""
								id="allPendingFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=P"></a>
							<h5 id="allPendingFiles">${allPendingFiles}</h5>

						</c:if>
						
						<c:if test="${ not empty pendingFilesIGRS}">
                   		 Pending Files By IGRS :
                   		 
                   		 <a class=""
								id="allPendingFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=P"></a> 
							<h5 id="allPendingFiles">${allPendingFiles}</h5>

						</c:if>

						<c:if test="${!not empty pendingFilesUser && !not empty pendingFilesIGRS}">
                    	 Approved Files By IGRS :
                    	 
                    	  <a class=""
								id="allPendingFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=A"></a> 
							<h5 id="allPendingFiles">${allPendingFiles}</h5>

						</c:if>
					</h5>
					<div class="">
						<canvas id="myChartPending" width="400" height="400"></canvas>
					</div>
				</div>
			</div>
		</div>
		<div class="col-lg-3 col-md-6 col-sm-12">
			<div class="card p-3 mb-2 approvedCard">

				<div class="">
					<h5 class="heading">


						<c:if test="${not empty pendingFilesUser}">
							 QC By NEEL : <br>    
							 <a class="" id="allApprovedFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=P"></a> 
							<h5 id="allApprovedFiles"><%-- ${allApprovedFiles} --%>
							</h5>
						</c:if>
						<c:if test="${ not empty pendingFilesIGRS}">
						QC By IGRS :
							 <a class="" id="allApprovedFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=P"></a> 
							<h5 id="allApprovedFiles"><%-- ${allApprovedFiles} --%>
							  <c:set var="dataBy" scope="session" value="${(totalFiles*70)/100}"/>
								<c:choose>
									<c:when test="${dataBy <= allApprovedFiles}">
								 ${allApprovedFiles}
								</c:when>
									<c:when test="${dataBy > allApprovedFiles}">
								  ${(totalFiles*70)/100}
								</c:when>
									<c:otherwise>
								0 (Something Wrong)
								</c:otherwise>
								</c:choose>
							</h5>
						</c:if>
						<c:if
							test="${!not empty pendingFilesUser && !not empty pendingFilesIGRS}">
							Pending Files For IGRS :
						 <a class="" id="allApprovedFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=P"></a> 
							<h5 id="allApprovedFiles">
							  <c:set var="dataBy" scope="session" value="${(totalFiles-(allPendingFiles+allRejectFiles))}"/>
								<c:choose>
									<c:when test="${dataBy < totalFiles}">
								 ${dataBy}
								</c:when>
									<c:otherwise>
								0 (Something Issue)
								</c:otherwise>
								</c:choose>
							</h5>
						</c:if>

					</h5>
					<div class="">
						<canvas id="myChartApproved" width="400" height="400"></canvas>
					</div>
				</div>
			</div>
		</div>

		<div class="col-lg-3 col-md-6 col-sm-12">
			<div class="card p-3 mb-2 RejectedCard">

				<div class="">
					<h5 class="heading">


						<c:if test="${ not empty pendingFilesUser}">
                   		 All Rejected Files:
                   		 <a class=""
								id="allRejectFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=R"></a> 
							<h5 id="allRejectFiles">${allRejectFiles}</h5>


						</c:if>
						<c:if test="${ not empty pendingFilesIGRS}">
							All Rejected Files:
                   		<a class=""
								id="allRejectFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=R"></a> 
							<h5 id="allRejectFiles">${allRejectFiles}</h5>
						</c:if>
						<c:if
							test="${! not empty pendingFilesUser && !not empty pendingFilesIGRS}">
                   		 All Rejected Files:
                   		 <a class=""
								id="allRejectFilesButton"
								href="${pageContext.request.contextPath}/filesInfo?uId=${uId}&status=R"></a> 
							<h5 id="allRejectFiles">${allRejectFiles}</h5>


						</c:if>
					</h5>
					<div class="">
						<canvas id="myChartRejected" width="400" height="400"></canvas>
					</div>
				</div>
			</div>
		</div>
	</div>
	<!-- end of card's -->
	<div class="container" style="background: aliceblue; margin-top: 1%;">
		<div class="row" style="background: green">
			<div class="col-lg-6 col-md-12">
				<div class="card p-3 mb-2 filesCard">
					<div class="">
						<div id="actictiesHeader">
							<h5 class="heading" style="float: left">Activities of files</h5>
							<c:if test="${not empty upload1 || not empty allMissingPDF}">

								<a onclick="getActivities(this.id)"
									id="${uId},${userType},${officeLevel}" class="ml-3 mr-5"> <i
									class="fa fa-refresh" aria-hidden="true" style="color: blue;"></i>
								</a>
								<a
									href="${pageContext.request.contextPath}/generateAllMissingPDF"
									class="btn btn-danger btn-sm" style="color: white;">Missing
									PDF</a>
							</c:if>

							<c:if test="${ empty upload1 ||  empty allMissingPDF}">
								<a onclick="getActivities(this.id)"
									id="${uId},${officeLevel},${userType}" class="ml-3 mr-5"> <i
									class="fa fa-refresh" aria-hidden="true" style="color: blue;"></i>
								</a>
							</c:if>

							<a href="${pageContext.request.contextPath}/generateAllReport"
								class="btn btn-danger btn-sm" style="color: white;">Export</a>
						</div>
						<div class="table-responsive"
							style="overflow-y: scroll; width: 100%; height: 225px;">
							<table id="sc" class="table"
								style="font-size: 12px; background-color: #2874A6; white-space: nowrap;">
								<thead>
									<tr style="color: white">
										<th>District</th>
										<c:if test="${not empty csvUploadView}">
											<th>CSV Uploaded</th>
										</c:if>
										<th>Pdf Uploaded</th>
										<c:if test="${not empty totalPage}">
											<th>Total-Page</th>
										</c:if>
										<!-- <th>Pending</th>
									<th>Approved</th>
									<th>Rejected</th> -->
									</tr>

								</thead>
								<tbody id="tbody" style="background: #e6f2ff;">

									<div class="d-none" id="temp">
										<img style="margin-left: 8rem;" alt="Reload Image"
											src="staticResources/images/reload.gif">
									</div>


								</tbody>
							</table>
						</div>
					</div>
				</div>
			</div>
			<div class="col-lg-6 col-md-12">
				<div class="card-group" style="height: 104%">
					<div class="card" style="border-radius: 1%">
						<h4 class="card-title text-center">Information</h4>
						<div class="card-body">
							<div class="card-group">
								<div class="card bg-danger text-center m-1">
									<!-- define style="width: 225px; -->
									<h4 class="card-title">Districts</h4>
									<div class="card-body text-center">
										<span><i class="fa fa-university" aria-hidden="true"
											style="font-size: 70px;"></i></span>
										<p class="card-text" style="text-decoration: none !important;">${districtSize}</p>
									</div>
								</div>
								<div class="card bg-danger text-center m-1">
									<h4 class="card-title">Sub-Registrars</h4>
									<div class="card-body text-center">
										<span><i class="fa fa-home" aria-hidden="true"
											style="font-size: 70px;"></i></span>
										<p class="card-text" style="text-decoration: none !important;">${registrarSize}</p>
									</div>
								</div>
								<div class="card bg-danger text-center m-1">
									<h4 class="card-title">Users</h4>
									<div class="card-body text-center">
										<span><i class="fa fa-users" aria-hidden="true"
											style="font-size: 70px;"></i></span>
										<p class="card-text" style="text-decoration: none !important;">${userSize}</p>
									</div>
								</div>
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
</div>



<style>
body {
	background-color: #eee
}
.inactiveLink {
   pointer-events: none;
   cursor: default;
}
.card {
	border: none;
	border-radius: 10px;
	margin: 10px 2px 20px;
}

.fa{
margin-right: auto !important;
}

.filesCard {
	background: lightgrey;
}

.pendingCard {
	background: #ccd9ff;
	color: #0033cc;
}

.approvedCard {
	background: #ccffdd;
	color: #009900;
}

.rejectedCard {
	background: #ffcccc;
	color: #cc3300;
}

.c-details span {
	font-weight: 300;
	font-size: 13px
}

.progress {
	height: 10px;
	border-radius: 10px
}

.progress div {
	background-color: red
}

.text1 {
	font-size: 14px;
	font-weight: 600
}

.text2 {
	color: #a5aec0
}

.flex {
	-webkit-box-flex: 1;
	-ms-flex: 1 1 auto;
	flex: 1 1 auto
}

@media ( max-width :991.98px) {
	.padding {
		padding: 1.5rem
	}
}

@media ( max-width :767.98px) {
	.padding {
		padding: 1rem
	}
}

.padding {
	padding: 5rem
}

.card {
	background: #fff;
	border-width: 0;
	border-radius: .25rem;
	box-shadow: 0 1px 3px rgba(0, 0, 0, .05);
	margin-bottom: 1.5rem
}

.card {
	position: relative;
	display: flex;
	flex-direction: column;
	min-width: 0;
	word-wrap: break-word;
	background-color: #fff;
	background-clip: border-box;
	border: 1px solid rgba(19, 24, 44, .125);
	border-radius: .25rem
}

.card-header {
	padding: .75rem 1.25rem;
	margin-bottom: 0;
	background-color: rgba(19, 24, 44, .03);
	border-bottom: 1px solid rgba(19, 24, 44, .125)
}

.card-header:first-child {
	border-radius: calc(.25rem - 1px) calc(.25rem - 1px) 0 0
}

card-footer, .card-header {
	background-color: transparent;
	border-color: rgba(160, 175, 185, .15);
	background-clip: padding-box
}

#tFootPanding select {
	border: 1px solid #2874A6;
}

::placeholder { /* Chrome, Firefox, Opera, Safari 10.1+ */
	color: #2874A6;
	opacity: 1; /* Firefox */
}

.btn:hover {
	color: red !important;
	font-size: 16px;
}
.modal-content {
	width: 35%;
	height: 150px;
	top: -100px !important;
	margin: 10% 32%;
}

.modal-header {
	background-color: #387403;
	height: inherit;
}
</style>

<script type="text/javascript">
	function chart() {
		Chart.defaults.global.datasets.bar.categoryPercentage = 0.95;

	var totalUploadedFiles = document.getElementById('totalUploadedFiles');
	var tuf = totalUploadedFiles.textContent.replace(/(\r\n|\n|\r|\t)/gm, "")
			|| totalUploadedFiles.innerText.replace(/(\r\n|\n|\r|\t)/gm, "");

	var allRejectFiles = document.getElementById('allRejectFiles').innerHTML;
	var allPendingFiles = document.getElementById('allPendingFiles').innerHTML;
		var allApprovedFiles = document.getElementById('allApprovedFiles').innerHTML;
		/*********************   For Approved By Neel  **********************************/

		var ctx = document.getElementById('myChartPending'); // node
		var xValues = [ "Approved Files", "Remaining files" ];
		var yValues = [  allPendingFiles ,tuf-allPendingFiles];
		var barColors = [ "#00aba9","#b91d47" ];

		new Chart(ctx, {
			type : "doughnut",
			data : {
				labels : xValues,
				datasets : [ {
					backgroundColor : barColors,
					data : yValues
				} ]
			},
			options : {
				title : {
					display : true,
				}
			}
		});

		/*********************   For Approved  By  IGRS  **********************************/

		var ctx = document.getElementById('myChartApproved'); // node
		var xValues = [ "Approved Files ", "Remaining Files" ];
		var yValues = [ allApprovedFiles,tuf-allApprovedFiles ];
		var barColors = [ "#00aba9","#b91d47" ];

		new Chart(ctx, {
			type : "doughnut",
			data : {
				labels : xValues,
				datasets : [ {
					backgroundColor : barColors,
					data : yValues
				} ]
			},
			options : {
				title : {
					display : true,
				}
			}
		});

		/*********************   For Rejected Files **********************************/

		var ctx = document.getElementById('myChartRejected'); // node
		var xValues = [ "Rejected Files", "Remaining Files" ];
		var yValues = [allRejectFiles, tuf-allRejectFiles ];
		var barColors = [ "#00aba9","#b91d47" ];

		new Chart(ctx, {
			type : "doughnut",
			data : {
				labels : xValues,
				datasets : [ {
					backgroundColor : barColors,
					data : yValues
				} ]
			},
			options : {
				title : {
					display : true,
				}
			}
		});
	}
</script>