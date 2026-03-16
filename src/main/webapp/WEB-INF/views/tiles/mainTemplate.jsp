<%--
    Document   : Main Template
    Author     : Preeti Rani
    mobile view done
--%>
<%@page pageEncoding="UTF-8"%>
<%-- <%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%> --%>
<%@ page isELIgnored="false"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://tiles.apache.org/tags-tiles" prefix="tiles"%>

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title><tiles:getAsString name="title" /></title>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<!-- 		<link rel="stylesheet" href="<c:url value='staticResources/styleSheets/dms.css'/>"/>-->
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/base.css'/>" />
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="<c:url value='staticResources/styleSheets/bootstrap.min.css'/>" />
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="<c:url value='staticResources/styleSheets/font-awesome.min.css'/>" />
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="<c:url value='staticResources/styleSheets/sub.css'/>" />

<link rel="stylesheet" type="text/css"
	href="<c:url value='staticResources/styleSheets/cform.css'/>" />

<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/tableManager.css'/>" />
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/table.min.js'/>"></script>
<script type="text/javascript"
	src="<c:url value='/staticResources/scripts/TrackLogin.js'/>"></script>
<!--===============================================================================================-->

<!-- page css by ankush-->
<link rel="stylesheet"
	href="<c:url value='staticResources/styleSheets/mainTemplate.css'/>" />
<style>
h1 {
	font-size: 1rem !important;
}
</style>

	<link rel="icon" type="image/x-icon" href="favicon.ico">

</head>
<body class="bdy-bg" style="background: #DCDCDC !important"
	onload="openMail('${uId}')">
	<!-- header -->
	<div class="container-fluid">

		<div class="row">

			<!-- side menu -->
			<div class="col-lg-1 col-sm-1 col-1">

				<div class="row">
					<div class="col-sm-2 menuMobile">
						<a href="#" onclick="showSideMenu();"> <i id="menuButton"
							style="font-size: 30px" class="fa fa-bars mt-5"></i></a>
					</div>
					<div class="col-md-12 col-sm-10 menu" id="sideMenu">
						<tiles:insertAttribute name="menu" />
					</div>
				</div>

			</div>
			<div class="col-lg-11 col-sm-12 col-12">
				<!-- header row -->
				<div class="row">
					<div class="col-md-2 col-sm-12 col-12 logo-img">
						<img
							src="${pageContext.request.contextPath}/staticResources/images/ch.png"
							alt="logo" class="rounded-circle img-fluid">
					</div>
					<div class="col-md-7 col-sm-12 col-12">
						<p class="text-center titleText">INSPECTOR GENERAL OF
							REGISTRATION AND SUPERINTENDENT OF STAMP</p>
					</div>
					<div class="col-md-3 col-sm-12 col-12">
						<i class="btn fa fa-user headIcon">
							<h6 id="headId"  data-value="${uId}"  style="max-width: 70px; overflow: hidden;">Hi, ${uId}</h6>
						</i>

						<c:if test="${not empty notify}">
							<a href="${pageContext.request.contextPath}/notifications"
								id="notifications"> <i class="btn  fa fa-bell headIcon"></i>
							</a>
						</c:if>
						<c:if test="${uId eq 'root' or uId eq 'CHIPS' or uId eq 'IGRS'}">
							<i class="fa fa-envelope"
								style="font-size: 30px; cursor: pointer;"
								onclick="openMail('${uId}')" data-toggle="modal"
								data-target="#mailModal"></i>
							<span id="mailCount" class="fa-stack fa-3x has-badge headIcon"
								data-count="" style="display: inline !important;"> <!-- <i
								class="fa fa-bell fa-stack-1x fa-inverse"></i> -->
							</span>
						</c:if>
						<a href="${pageContext.request.contextPath}/logout"> <i
							class="btn fa fa-sign-out text-danger headIcon">
								<h5>Log Out</h5>
						</i>
						</a>
					</div>
				</div>
				<!-- end header -->
				<div class="row" style="margin-right: 0px;">
					<!-- navigation bar and template -->
					<div class="col-lg-12 col-sm-12">
						<div class="" id="grad1">
							<div class="row justify-content-center" style="">
								<section id="body" style="width:100%"> <tiles:insertAttribute
									name="body" /> </section>
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>

	<!--===============================================================================================-->
	<script language="javascript">
		$('.dropdown-menu a.dropdown-toggle').on(
				'click',
				function(e) {
					if (!$(this).next().hasClass('show')) {
						$(this).parents('.dropdown-menu').first().find('.show')
								.removeClass("show");
					}
					var $subMenu = $(this).next(".dropdown-menu");
					$subMenu.toggleClass('show');

					$(this).parents('li.nav-item.dropdown.show').on(
							'hidden.bs.dropdown',
							function(e) {
								$('.dropdown-submenu .show')
										.removeClass("show");
							});
					return false;
				});

		function showSideMenu() {
			if ($('#menuButton').hasClass('fa-bars')) {
				$('#sideMenu').css('display', 'block');
				$('#menuButton').removeClass('fa-bars');
				$('#menuButton').addClass('fa-times');
			} else {
				$('#sideMenu').css('display', 'none');
				$('#menuButton').removeClass('fa-times');
				$('#menuButton').addClass('fa-bars');
			}

		}
	</script>
	<!--===============================================================================================-->
	<script src="<c:url value='/staticResources/scripts/popper.js' />"></script>
	<script
		src="<c:url value='/staticResources/scripts/bootstrap.min.js' />"></script>
	<!--===============================================================================================-->

	<!-- update by @Ankush on 05-08-2022 -->
	<!-- ApiNote Show message for Root -->
	<!-- Modal -->
	<div class="modal fade" id="mailModal" tabindex="-1" role="dialog" aria-labelledby="exampleModalLabel" aria-hidden="true">
  <div class="modal-dialog" role="document" style="max-height: 500px !important; overflow: auto !important;">
    <div class="modal-content-1">
      <div class="modal-header-1">
        <h5 class="modal-title" id="exampleModalLabel">Message</h5>
        <button type="button" class="close" data-dismiss="modal" aria-label="Close" style="cursor: pointer;">
          <span aria-hidden="true">&times;</span>
        </button>
      </div>
      <div class="modal-body" id="messageBox">
      
      </div>
      <div class="modal-footer-1">
        <button type="button" class="btn btn-secondary" data-dismiss="modal" style="cursor: pointer;">Close</button>
      </div>
    </div>
  </div>
</div>
</body>
</html>