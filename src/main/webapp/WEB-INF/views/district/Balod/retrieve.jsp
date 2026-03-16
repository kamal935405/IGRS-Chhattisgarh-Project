<%-- 
    Document   : Retreive File Overview
    Author     : Preeti rani
      mobile view >> done
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="../../tiles/retrieveSubMenu.jsp" />
<script type="text/javascript"
	src="<c:url value='staticResources/scripts/retreive.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/searchRetrieve.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/verify.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='staticResources/scripts/virtualKeyboard.js'/>"></script>


<script>
	function includeRetrievePage(subDistrict, district) {

		$
				.ajax({
					type : "GET",
					dataType : 'text',
					url : 'includeRetrievePage?subDistrict=' + subDistrict
							+ '&district=' + district,
					cache : false,
					success : function(response) {
						document.getElementById('subDistrictPage').innerHTML = response;
					},
					error : function(error) {
					}

				});

	}

	function report(sno, right, flage, statusBut, subDistrict) {
		document.getElementById('reportForm').submit();
	}
</script>

<!-- ============ Start breadcrumb ================== -->
<!-- <ul class="breadcrumb">
	<li><a href="#">Home</a></li>
	<li><a href="#">Pictures</a></li>
	<li><a href="#">Summer 15</a></li>
	<li>Italy</li>
</ul> -->
<!-- ============  End breadcrumb  ================== -->


<div class="container">
	<div class="row">
		<div class="col-lg-3 col-md-12">
			<div class="form-style-8">
				<p class="h6 font-weight-bold">List Of ${district} Registrar</p>
				<c:forEach items="${subDistrict}" var="subDistrict">
					<div class="row">
						<div class="col-12  border-3 h5 p-1"
							style="background-color: #ffebcc">
							<i class="fa fa-building" style="color: crimson;"
								aria-hidden="true"></i> <a
								onclick="includeRetrievePage('${subDistrict}','${district}');"
								style="cursor: pointer;">${subDistrict} </a>
						</div>
					</div>
				</c:forEach>
			</div>

		</div>
		<div class="col-lg-9 col-12">
			<div class="form-style-8" id="subDistrictPage"></div>
		</div>
	</div>
</div>

<script>
	function formateDOR(id) {
		//handle backspace event
		if (event.keyCode == 8)
			return;
		id = id.trim();
		var date = $("#" + id).val();

		if (date.length == 2) {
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
		$("#" + id).val(date);

	}
	function formateDORbackend(id) {
		var date = $("#" + id).val();
		var date2 = date.split("-");
		var d = date.value = date2[2] + "-" + date2[1] + "-" + date2[0];
		$("#" + id).val(d)

	}
</script>

<style>
.border-3 {
	border: 2px solid orange;
	border-bottom: 4px solid orange;
}
</style>