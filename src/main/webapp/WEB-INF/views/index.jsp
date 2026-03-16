<%-- 
    Document   : index page >> login user
--%>
<%-- <%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%> --%>
<%@page import="javax.imageio.ImageIO"%>
<%@page import="java.io.File"%>
<%@page import="java.awt.image.BufferedImage"%>
<%@page import="com.ak.controllers.CaptchaImage"%>
<%@page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">

<head>
<!-- Required meta tags -->
<meta charset="utf-8">
<meta name="viewport"
	content="width=device-width, initial-scale=1, shrink-to-fit=no">

<!-- Bootstrap CSS-->
<link rel="stylesheet" type="text/css"
	href="staticResources/styleSheets/bootstrap.min.css">

<!-- fa fa icon -->
<link rel="stylesheet" type="text/css"
	href="staticResources/styleSheets/font-awesome.min.css">

<!-- script -->
<script type="text/javascript " src="staticResources/scripts/sha.js"></script>
<link rel="icon" type="image/x-icon" href="favicon.ico">


<title>IGRS</title>
</head>

<body>
	<%
	if (request.getParameter("captcha") != null && session.getAttribute("captchaStr") != null) {
		if (session.getAttribute("captchaStr").equals(request.getParameter("captcha"))) {
			String result = "Invalid Entry.... :(";
			String color = "red";
		}
	}

	CaptchaImage obj = new CaptchaImage();

	BufferedImage ima = obj.getCaptchaImage();
	String webPath = application.getRealPath("/").concat("staticResources/images/");
	File outputfile = new File(webPath.concat("/captcha.jpg"));
	ImageIO.write(ima, "jpg", outputfile);
	String captchaStr = obj.getCaptchaString();
	session.setAttribute("captchaStr", captchaStr);
	%>
	<div class="container-fluid" style="font-family: Raleway-SemiBold;">

		<div class="row">

			<div class="col-lg-6 col-sm-12 float-left mt-5">
				<h2 class="font-weight-bold text-center text-primary">Document
					Management System</h2>
				<img src="staticResources/images/Chhattisgarh_logo.png"
					class="img-fluid" width="100%">
			</div>
			<div class="col-lg-6 col-sm-12"
				style="background-image: linear-gradient(to bottom, #66bfff 0%, #61c2ff 25%, #61c2ff 51%, #458aff 71%, #458aff 100%); border-radius: 4px;">

				<div class="bg-white p-3 border border-primary"
					style="border-radius: 4px;margin: 5% 10%;">
					<h3 class="text-center text-success">Login</h3>
					<b class="text-danger h5">${msg}</b>
					<form action="login" id="loginForm" method="post">
						<div class="form-group px-4" data-validate="Username is required">
							<label for="exampleInputEmail1">USER-NAME</label> <input
								type="text" class="form-control" id="userId"
								aria-describedby="emailHelp" autocomplete="off"
								required="required" onkeyup="greenBorder(this)" name="userId">
							<small id="emailHelp" class="form-text text-muted">We'll
								never share your details with anyone else.</small>
						</div>
						<div class="form-group px-4">
							<label for="exampleInputPassword1">PASSWORD</label> <input
								type="password" class="form-control" id="password"
								autocomplete="off" required="required"
								onkeyup="greenBorder(this)" name="password"> <i
								class="btn float-right fa fa-eye-slash"
								style="position: relative; top: -33px;" id="passwordtoggle"></i>
						</div>

						<div class="form-group px-5">
							<img src="staticResources/images/captcha.jpg"
								class="img-fluid w-75" style="max-height: 65px">
						</div>
						<div class="form-group px-4">
							<label>Captcha</label> <input type="text" id="captcha"
								class="form-control" autocomplete="off" required="required"
								name="captcha" onkeyup="greenBorder(this)">
						</div>
						<div class="form-group px-5">
							<button class="btn btn-success form-control"
								onclick="mySubmit(this)">Login</button>
						</div>
					</form>
					<div class="row">
						<div class="col-12 text-center text-danger">For Neel Data
							Company Purpose:-</div>
					</div>
					<div class="row text-center mt-2">
						<div class="col-lg-6 col-md-6 col-sm-12">
							<a style="color: green;"
								href="http://103.51.8.133:8003/dataEntry"> UPLOAD LOGIN</a>

						</div>
						<div class="col-lg-6 col-md-6 col-sm-12">
							<a style="color: blue;" href="http://103.51.8.133:8002/qcproject">
								VERIFY LOGIN</a>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
	<!--===============================================================================================-->
	<script src="staticResources/scripts/jquery-3.2.1.min.js"></script>
	<!--===============================================================================================-->
	<script src="staticResources/scripts/animsition.min.js"></script>
	<!--===============================================================================================-->
	<script src="staticResources/scripts/popper.js"></script>
	<script src="staticResources/scripts/bootstrap.min.js"></script>
	<!--===============================================================================================-->
	<script src="staticResources/scripts/select2.min.js"></script>
	<!--===============================================================================================-->
	<script src="staticResources/scripts/moment.min.js"></script>
	<script src="staticResources/scripts/daterangepicker.js"></script>
	<!--===============================================================================================-->
	<script src="staticResources/scripts/countdowntime.js"></script>
	<!--===============================================================================================-->
	<script src="staticResources/scripts/main.js"></script>

	<script>
		$('#passwordtoggle').click(function() {
			if ($('#password').attr('type') == "password") {
				$('#password').attr("type", "text");
				$('#passwordtoggle').removeClass('fa-eye-slash');
				$('#passwordtoggle').addClass('fa-eye');

			} else {
				$('#password').attr("type", "password");
				$('#passwordtoggle').removeClass('fa-eye');
				$('#passwordtoggle').addClass('fa-eye-slash');
			}
		});

		function greenBorder(obj) {
			$(obj).css('border', 'solid 1px green');
		}

		function mySubmit(obj) {
			var userId = document.getElementById('userId');
			var password = document.getElementById('password');
			if ($('#userId').val().length == 0) {
				$('#userId').css('border', 'solid 1px red');
				return;
			}
			if ($('#password').val().length == 0) {
				$('#password').css('border', 'solid 1px red');
				return;
			}
			if ($('#captcha').val().length == 0
					|| $('#captcha').val().length != 4) {
				$('#captcha').css('border', 'solid 1px red');
				return;
			}
			var hashObj = new jsSHA("SHA-512", "TEXT", {
				numRounds : 1
			});
			hashObj.update(password.value);
			var hash = hashObj.getHash("HEX");
			password.value = hash;
			document.getElementById('loginForm').submit();
		}
	</script>
</body>
</html>