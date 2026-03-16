var sleep = (delay) => new Promise((resolve) => setTimeout(resolve, delay));

var httpResponse;
function checkMailOnServer() {
	//delete table
	$('#messageBox').html('');
	//call ajax
	$.ajax({
		url: "clientLoginInformation",
		async: true,
		success: function(response) {
			httpResponse = response;
			//console.log(response);
			$('#mailCount').attr("data-count", response.length);
			
			var html="";
			for (var i=0; i<response.length;i++)
			{
			html=html+'<h6> '+(i+1)+'. '+response[i]+'</h6>';
			}
			$('#messageBox').html(html);
		},
		$error: function(error) {
			$('#mailCount').attr("data-count", "0");
			 console.log(error);
			 }
	});

}

function openMail(uId) {
    if (uId == 'root' || uId=='IGRS' || uId=='CHIPS')
    //call server
    checkMailOnServer();
}


