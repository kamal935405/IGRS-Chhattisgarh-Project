<%-- 
    Document   : Update JSON file's
    Author     : @Ankush
    ApiNote    : Access only via root
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>





<c:if test="${not empty msg}">
	<div id="myModal" class="base-modal" style="display: block;">
		<div class="base-modal-content" style="width: 40%;">
			<div class="base-container">
				<br>
				<p class="h4" style="text-align: center; font-family: cambria math;">${msg}</p>
				<button class="btn btn-success"
					style="margin-left: 45%; margin-bottom: 5%; cursor: pointer;"
					onclick="document.getElementById('myModal').style.display='none'">
					<p class="h5" style="font-family: cambria; text-align: center;">OK</p>
				</button>
			</div>
		</div>
	</div>
</c:if>

<div id="authModal" class="modal" style="display: none;">
	<div class="modal-content"
		style="width: 35%; background-color: #387403; height: 150px; top: 15px; margin-left: 435px;">
		<div class="modal-header" style="background-color: #387403;">
			<span class="close"
				onclick="document.getElementById('authModal').style.display='none'"
				style="color: #FFFFFF; margin-left: 385px; cursor: pointer;">&times;</span>
		</div>
		<p style="text-align: center; color: #ffffff;" class="h3 mt-3"
			id="authContentPara"></p>

	</div>
</div>

<jsp:include page="../tiles/userVerifySubMenu.jsp" />

<div class="form-style-8">
	<p class="h2" style="text-align: center; color: #567080;">Update
		JSON</p>


	<form action="updateJson" method="post" class="form-group">
		<div class="row">
			<div class="col-1"></div>
			<div class="col-lg-3 col-12 off">

				<label for="fileName">Select Json File:</label>
			</div>

		</div>

		<div class="row">
			<div class="col-12 text-center">
				<input type="submit" class="btn btn-primary">
			</div>
		</div>
	</form>
</div>