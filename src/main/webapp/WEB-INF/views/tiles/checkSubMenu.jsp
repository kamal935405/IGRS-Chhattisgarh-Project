<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<style>
.navbar {
	overflow: unset !important;
	background-color: none;
	width: auto !important;
	height: auto !important;
}
.fa{
    font-size: 23px;
    margin-right: 10px;
}
.nav-item:hover{
    background: lightskyblue;
    color: black !important;
    border-radius: 3px;
    font-size: 17px;
}
</style>
<div class="base-bar">
	<div class="navBody"
		style="border-radius: 1px; background-color: #387403;background-image: linear-gradient(to bottom, #66bfff 0%, #61c2ff 25%, #61c2ff 51%, #66bfff 71%, #458aff 100%); padding: 10px;">
		
		
		
		<div id="on_attendance">
			<!--   Start Profile Links -->
			<nav class="navbar navbar-expand-lg"
				style="background: transparent; color: white !important">
				<ul class="nav navbar-nav">
				   <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/deleteFileReport"
							style="color: white;"><i class="fa fa-trash"
								aria-hidden="true"></i>Delete File</a></li>
								
				   </c:if>
				   
				  <li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/missingVolume"
							style="color: white;"><i class="fa fa-file-excel-o"
								aria-hidden="true"></i>Missing</a>
								</li>
							
								
							<%-- 	<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/missingPdf"
							style="color: white;"><i class="fa fa-file-excel-o"
								aria-hidden="true"></i>Missing Document</a>
								</li>
							 --%>
								
								
				   
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/MismatchEntry"
							style="color: white;"><i class="fa fa-file-text-o"
								aria-hidden="true"></i>Compare Data</a></li>
					
				   
				   
					<%-- 	<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/MismatchDocumentEntry"
							style="color: white;"><i class="fa fa-file-o"
								aria-hidden="true"></i>Document No </a></li> --%>
								
				
				   
				    
						<%-- <li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/MismatchNoofDocumentsEntry"
							style="color: white;"><i class="fa fa-bars"
								aria-hidden="true"></i>No of Documents </a></li> --%>
								
				<!--  it is used for getting volume sequence data by lots (kamal)  -->
				   <%-- <c:if test="${uId eq 'root'}">
				    
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/mismatchVolumeSequence"
							style="color: white;"><i class="fa fa-file-pdf-o"
								aria-hidden="true"></i>Volume Sequence </a></li>
  

						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/mergeDeletedFiles"
							style="color: white;"><i class="fa fa-file-pdf-o"
								aria-hidden="true"></i>Merge Deleted Files</a></li>
					
					 </c:if> --%>
					 
					 
					 <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/createVolumeLots"
							style="color: white;"><i class="fa fa-file-pdf-o"
								aria-hidden="true"></i>Lots Related</a></li>
					 </c:if>
					 
					  <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/FilesStatus"
							style="color: white;"><i class="fa fa-files-o"
								aria-hidden="true"></i>Files Status</a></li>
					 </c:if>
					 
					  <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/volumeSequenceData"
							style="color: white;"><i class="fa fa-database"
								aria-hidden="true"></i>Volume Data</a></li>
					 </c:if>
					 
					  <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/dailyReport"
							style="color: white;"><i class="fa fa-check"
								aria-hidden="true"></i>Daily Report</a></li>
					 </c:if>
					 
					  <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/dataCorrection"
							style="color: white;"><i class="fa fa-check"
								aria-hidden="true"></i>Data Correction</a></li>
					 </c:if>
					 
					 
					  <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/dataInformation"
							style="color: white;"><i class="fa fa-info-circle"
								aria-hidden="true"></i>Data Information</a></li>
					 </c:if>
					 
					<%--   <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/lotsFileIds"
							style="color: white;"><i class="fa fa-book"
								aria-hidden="true"></i>Lots File Ids</a></li>
					 </c:if>
					 
					  <c:if test="${uId eq 'root'}">
						<li class="nav-item"><a class="nav-link"
							href="${pageContext.request.contextPath}/lotsFilesStatus"
							style="color: white;"><i class="fa fa-book"
								aria-hidden="true"></i>Lots Files Status</a></li>
					 </c:if> --%>
				</ul>
			</nav>
			<!--   End Profile Links -->
		</div>
		
	</div>
</div>
