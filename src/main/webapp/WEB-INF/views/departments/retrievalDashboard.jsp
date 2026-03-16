<%-- 
   Document   : retrieval Dashboard
   Created on : 03 11, 2020, 05:32:32 PM.
   Author     :  Preeti Rani 
     mobile view >> done
   
   --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<script type="text/javascript "
	src="${pageContext.request.contextPath}/staticResources/scripts/helpMenu.js"></script>
<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>

<script type="text/javascript">
	
</script>
<jsp:include page="../tiles/retrieveSubMenu.jsp" />

<!-- ============ Start breadcrumb ================== -->
<!-- <ul class="breadcrumb">
  <li><a href="#">Home</a></li>
  <li><a href="#">Pictures</a></li>
  <li><a href="#">Summer 15</a></li>
  <li>Italy</li>
</ul> -->
<!-- ============ Start End ================== -->

<div class="container form-style-8">
	<div class="row">
		<div class="col-12">
			<p class="h3 text-center font-weight-bold">List Of District:</p>
		</div>
	</div>

	<c:forEach items="${allDistricts}" var="district">
		<div class="row  border-3 m-1" style="background-color: #ffebcc">
			<div class="col-12 h4 p-1">
				<i class="fa fa-building" style="color: crimson;" aria-hidden="true"></i>
				<a
					onclick="selectSubDistrictDropdown('${district}','${uId}','1','Retreive');"
					style="cursor: pointer;">${district} </a>
			</div>
		</div>
	</c:forEach>

</div>

<style>
.border-3 {
	border: 2px solid orange;
	border-bottom: 4px solid orange;
}
</style>
