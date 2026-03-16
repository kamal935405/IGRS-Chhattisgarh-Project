<%-- 
    Document   : login DataEntry user
--%>

<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@page import="javax.imageio.ImageIO"%>
<%@page import="java.io.File"%>
<%@page import="java.awt.image.BufferedImage"%>
<%@page import="com.ak.controllers.CaptchaImage"%>
<!DOCTYPE html>
<html lang="en">
<head>
<title>IGRS</title>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<!--===============================================================================================-->
<link rel="icon" type="image/png" href="images/icons/favicon.ico" />
<!--===============================================================================================-->
<script type="text/javascript "src="${pageContext.request.contextPath}/staticResources/scripts/sha.js"></script>
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/bootstrap.min.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/font-awesome.min.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/icon-font.min.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/animate.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/hamburgers.min.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/animsition.min.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/select2.min.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/daterangepicker.css">
<!--===============================================================================================-->
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/util.css">
<link rel="stylesheet" type="text/css"
	href="${pageContext.request.contextPath}/staticResources/styleSheets/main.css">
<!--===============================================================================================-->



<style>
@font-face {
	font-family: 'password';
	font-style: normal;
	font-weight: 400;
	src:
		url(https://jsbin-user-assets.s3.amazonaws.com/rafaelcastrocouto/password.ttf);
}

input.password {
  font-family: 'password';
  width: 100px; height: 16px;  
}
</style>
</head>
<body style="background-color: #C4FDC3;overflow: hidden;">
	
	<div class="limiter">
		<div class="container-login100"
			style="padding: 0px !important; background: white;">
			<div style="width: 50%; background: white;">
				<div class="p-l-85 p-r-85">
					<div style="float: center; text-align: center; color: #458aff;">
						<h2>
							<b>Document Management System</b>
						</h2>
					</div>
				</div>
				<div class=" p-l-85 p-r-85 p-b-55" style="">
					<div
						style="float: center; text-align: center; height: px; width: 100%;">
						<img width="100%"
							src="${pageContext.request.contextPath}/staticResources/images/Chhattisgarh_logo.png">
					</div>
				</div>
			</div>
			<div
				style="width: 50%; background-image: linear-gradient(to bottom, #66bfff 0%, #61c2ff 25%, #61c2ff 51%, #458aff 71%, #458aff 100%);">

				<div class="wrap-login100 p-l-85 p-r-85 p-t-55 p-b-55"
					style="margin: 10% 17%;">

					<form class="login100-form validate-form flex-sb flex-w"
						action="${pageContext.request.contextPath}/Uploadlogin"
						class="login-form" method="post">

						<span style="text-align: center; color: green;"
							class="login100-form-title p-b-11">
							<h5>
								<b> Upload Login</b>
							</h5>
							<br> <b
							style="color: red; text-align: center; font-size: 12px;">${msg}</b>
						</span> <span class="txt1 p-b-11"> User-name </span>
						<div class="wrap-input100 validate-input m-b-36"
							data-validate="Username is required">
							<input class="input100" type="text" name="userId" id="userId"
								autocomplete="off"> <span class="focus-input100"></span>
						</div>

						<span class="txt1 p-b-11"> Password </span>
						<div class="wrap-input100 validate-input m-b-12"
							data-validate="Password is required">
							<span class="btn-show-pass"> <i class="fa fa-eye"></i>
							</span> <input class="input100" type="password" name="password"
								id="password" autocomplete="off"> <span
								class="focus-input100"></span>
						</div>

						<span class="txt1">
							<center>
								<img alt="Captcha"
									src="${pageContext.request.contextPath}/staticResources/images/captcha1.jpg"
									style="width: 267px; height: 65px; margin-bottom: 10px;">
								<%-- <a class="btn btn-danger" href="${pageContext.request.contextPath}/getCaptchaImage"><i class="fa fa-refresh" aria-hidden="true"></i></a> --%>
							</center>
						</span><br>
						<div class="wrap-input100 validate-input"
							style="margin-bottom: 10px;" data-validate="Captcha is required">
							<input type="text" id="captcha" value="" name="captcha"
								style="font-family: Raleway-Medium; width: 100%; margin-bottom: 5px; font-size: 18px; padding: 2px 15px; height: 34px;"
								autocomplete="off">
						</div>

						<div class="container-login100-form-btn">
							<button class="login100-form-btn" onclick="mySubmit(this)">Login</button>

						</div>

						<div class="container-login100-form-"></div>



					</form>
				</div>
			</div>
		</div>
	</div>

	<div id="dropDownSelect1"></div>

	<!--===============================================================================================-->
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/jquery-3.2.1.min.js"></script>
	<!--===============================================================================================-->
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/animsition.min.js"></script>
	<!--===============================================================================================-->
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/popper.js"></script>
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/bootstrap.min.js"></script>
	<!--===============================================================================================-->
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/select2.min.js"></script>
	<!--===============================================================================================-->
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/moment.min.js"></script>
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/daterangepicker.js"></script>
	<!--===============================================================================================-->
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/countdowntime.js"></script>
	<!--===============================================================================================-->
	<script
		src="${pageContext.request.contextPath}/staticResources/scripts/main.js"></script>
	<script type="text/javascript">
		function mySubmit(obj) {
			var userId = document.getElementById('userId');
			var password = document.getElementById('password');
			var hashObj = new jsSHA("SHA-512", "TEXT", {
				numRounds : 1
			});
			hashObj.update(password.value);
			var hash = hashObj.getHash("HEX");
			password.value = hash;
			//document.getElementById('loginForm').submit();
		}

		function userIdFunction() {
			var textPattern = /^[0-9a-zA-Z]+$/;
			var userId = document.forms["loginForm"]["userId"].value;
			if (!userId.match(textPattern)) {
				document.getElementById("userIdPatternError").style.display = 'block';
				return false;
			} else {
				document.getElementById("userIdPatternError").style.display = 'none';
			}
		}
	</script>

</body>
</html>