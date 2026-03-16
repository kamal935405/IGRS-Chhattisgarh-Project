
<%-- 
    Document   : error Page
  
--%><%@ page session="false"%>
<html>
<head>
<title>Home</title>
</head>
<body>
	<div>
		<center>
			<div
				style="width: 100%; background: #0E334A; color: white; margin: 10px; padding: 10px;">
				<h2>${errorMsg}</h2>
			</div>
			<div>
				<img width="50%"
					src="${pageContext.request.contextPath}/staticResources/images/error.jpg">
			</div>
			<h1><b style="color:red">Session logout</b></h1>
			<div>
				<a href="${pageContext.request.contextPath}/">Back to login
					page.</a>
			</div>
	</div>
	</center>
</body>
</html>