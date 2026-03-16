<%-- 
    Document   : Verify File
    Author     : Preeti rani
--%>


<%@page pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="../../tiles/verifySubMenu.jsp" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/retreive.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/searchRetrieve.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/verify.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/virtualKeyboard.js'/>"></script>


<script>
	/* 
	 updated by:- kamal 
	 Date :23-11-2021
	 Api note:- putting status value 'P' in case of all panding export and 'R' for all reject files 
	 change in line:-34 to 44
	 */

	/* create by ankush */
	function tableIsEmpty(report, status, suDistrict, district,isFull) {
		var table = document.getElementById('recordTable');
		var rowCount = table.rows.length;
		if (rowCount > 1) {
			
			if (status == 'S') {
				var isChecked = $("input[type=checkbox]").is(":checked");
				if (isChecked == true) {
					//status value
					document.getElementById('statusBut').value="";
					document.getElementById('reportFormAllFileTable').submit();
				} else if (status == 'P') {
					document.getElementById('reportFormAllFileTable').submit();
				} else if (status == 'R') {
					document.getElementById('reportFormAllFileTable').submit();
				} else {
					setContent('Please Select Atleast Record by check checkbox');
				}
			} else {
				report1('', report, '1', status, suDistrict, district,isFull);
			}
		} else {
			setContent('Please Search Atleast One Record');
		}
	}


	function deleteRecord(report, status, suDistrict, district) {
		
		
		var table = document.getElementById('recordTable');
		var allCheckBox = document.getElementsByName('snos1');
		var rowCount = table.rows.length;
		if (rowCount > 1) {
			if (status == 'D') {
				var isChecked = $("input[type=checkbox]").is(":checked");
				

					if (isChecked == true ) {
						document.getElementById('statusBut').value="D";
						document.getElementById('reportFormAllFileTable').submit();
						document.getElementById('statusBut').value="";

					//remove selected 
					for (var i = 0; i < allCheckBox.length; i++) {
						isCheckBoxChecked = allCheckBox[i].checked;
						if (isCheckBoxChecked) {
							document.getElementById('recordTable').deleteRow(
									i + 1);
							i = i - 1;
							;
						}
					}

				} else {
					setContent('Please Select Atleast Record by check checkbox');
				}
			} else {
				report1('', report, '1', status, suDistrict, district,"");
			}
		} else {
			setContent('Please Search Atleast One Record');
		}
	}

	function includeVerifyPage(subDistrict, district) {

		$
				.ajax({
					type : "GET",
					dataType : 'text',
					url : 'includeVerifyPage?subDistrict=' + subDistrict
							+ "&district=" + district,
					cache : false,
					success : function(response) {
						document.getElementById('subDistrictPage').innerHTML = response;
					},
					error : function(error) {
					}

				});

	}

	function formateDOR(id) {
		//handle backspace event
		if (event.keyCode == 8)
		return;
          
		var date = $("#"+id).val();
		date= date.trim(); 
		console.log(date);
		
		if (date.length == 2 ) {
			if (date > "31") {
				date = date.slice(0, -1);
			} else
				date = date + "-"
		}
		if (date.length == 5) {
			var month = date.split("-")[1];
			if (month > "12") {
				date = date.slice(0, -1);
			} else
				date = date + "-"
		}
		$("#"+id).val(date);

	}
	
	  function preventBackspace(e) {
	        var evt = e || window.event;
	        if (evt) {
	            var keyCode = evt.charCode || evt.keyCode;
	            if (keyCode === 8) {
	                if (evt.preventDefault) {
	                    evt.preventDefault();
	                } else {
	                    evt.returnValue = false;
	                }
	            }
	        }
	    }
</script>

<!-- ============ Start breadcrumb ================== -->
<!-- <ul class="breadcrumb">
	<li><a href="#">Home</a></li>
	<li><a href="#">Pictures</a></li>
	<li><a href="#">Summer 15</a></li>
	<li>Italy</li>
</ul> -->
<!-- ============  End breadcrumb================== -->

<div class="container" style="width: 100%">
	<div class="row">
		<div class="col-sm-3">
			<div class="form-style-8">
				<h6 style="text-align: center;">List Of ${district}
					Sub-Registrar</h6>
				<div class="panel-group">
					<div class="panel panel-default">
						<c:forEach items="${subDistrict}" var="subDistrict">
							<div class="panel-heading">
								<h6 class="panel-title">
									<i class="fa fa-building" style="color: crimson;"
										aria-hidden="true"></i> <a
										onclick="includeVerifyPage('${subDistrict}','${district}');"
										style="cursor: pointer;">${subDistrict} </a>
								</h6>
							</div>
						</c:forEach>
					</div>
				</div>
			</div>
		</div>
		<div class="col-sm-9 ">
			<div class="form-style-8">
				<div id="subDistrictPage"></div>
			</div>
		</div>
	</div>




</div>



<style>
.panel-heading {
	background-color: #ffebcc !important;
	color: #994d00 !important;
	border: 2px solid orange !important;
	padding: 7px 15px;
}

.panel-title {
	font-size: 14px;
}

.list-group-item {
	display: flex;
	font: normal normal normal 18px/1 FontAwesome;
}

.dropdown-item {
	text-decoration: none;
	color: black !important;
	font-size: 17px;
}

.dropdown-item:hover {
	font-size: 100%;
	background: orange;
	color: white;
}

.list-group-small {
	position: fixed;
	display: block;
}

ul.breadcrumb {
	margin-top: 10px;
	padding: 10px 16px;
	list-style: none;
	background-color: #eee;
}

ul.breadcrumb li {
	display: inline;
	font-size: 16px;
}

ul.breadcrumb li+li:before {
	padding: 8px;
	color: black;
	content: "/\00a0";
}

ul.breadcrumb li a {
	color: #0275d8;
	text-decoration: none;
}

ul.breadcrumb li a:hover {
	color: #01447e;
	text-decoration: underline;
}

textarea {
	height: 70px;
}
</style>
