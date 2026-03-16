<%-- 
    Document   : Upload File overview
    Created on : 30-04-2021
    Author     : Preeti Rani
     mobile view >> done
--%>
<%@page pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="../../tiles/uploadSubMenu.jsp" />
<script type="text/javascript"
	src="<c:url value='staticResources/scripts/virtualKeyboard.js'/>"></script>


<script>
	function includeUploadPage(subDistrict, district) {

		$
				.ajax({
					type : "GET",
					dataType : 'text',
					url : 'includeUploadPage?subDistrict=' + subDistrict
							+ '&district=' + district,
					cache : false,
					success : function(response) {
						document.getElementById('subDistrictPage').innerHTML = response;
					},
					error : function(error) {
					}

				});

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

<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content w-50 h-25">
			<div class="base-container text-center">
				<h4 class="h4 text-center">${msg}</h4>
				<button class="confBtn btn btn-success"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h6 text-center text-white">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>


<div class="container">
	<div class="row">
		<div class="col-lg-3 col-md-12 col-12">
			<div class="form-style-8">
				<p class="h6 font-weight-bold">List Of ${district} Registrar</p>
				<c:forEach items="${subDistrict}" var="subDistrict">
					<div class="row">
						<div class="col-12  border-3 h5 p-1"
							style="background-color: #ffebcc">
							<i class="fa fa-building" style="color: crimson;"
								aria-hidden="true"></i> <a
								onclick="includeUploadPage('${subDistrict}','${district}');"
								style="cursor: pointer;">${subDistrict} </a>
						</div>
					</div>
				</c:forEach>
			</div>
		</div>
		<div class="col-lg-9 col-md-12 col-12">
			<div class="form-style-8">
				<div id="subDistrictPage"></div>
			</div>
		</div>
	</div>
</div>
<style>
.border-3 {
	border: 2px solid orange;
	border-bottom: 4px solid orange;
}
</style>
