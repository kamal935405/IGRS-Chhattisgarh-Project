/**
 * 
 */
function selectAllCheckBoxes(source) {
	let checkboxes = document.querySelectorAll('input[type="checkbox"]');
	for (var i = 0; i < checkboxes.length; i++) {
		if (checkboxes[i] != source)
			checkboxes[i].checked = source.checked;
	}
}

function statusDiffrence() {
	let checkboxes = document.querySelectorAll('input[type="checkbox"]');
	document.getElementById('refreshPage').classList.remove('d-none');

	let fileIds = new Array();

	for (check of checkboxes) {
		if (check.value != "on") {
			if (check.checked) {
				fileIds.push(check.value);
			}
		}
	}

	$.ajax({
		type: 'POST',
		contentType: 'application/json',
		data: JSON.stringify(fileIds),
		url: 'statusDiffrence',
		success: function(success) {
			document.getElementById('refreshPage').classList.add('d-none');
			history.go(0);
			window.location.href = window.location.href;
		},
		error: function(error) {
			document.getElementById('refreshPage').classList.add('d-none');
			window.location.reload();
		}

	});

	document.getElementById('refreshPage').classList.add('d-none');


}


function statusDiffrenceBulk(){
	let checkboxes = document.querySelectorAll('input[type="checkbox"]');
	document.getElementById('loader').style.display="block";

	let fileIds = new Array();

	for (check of checkboxes) {
		if (check.value != "on") {
			if (check.checked) {
				fileIds.push(check.value);
			}
		}
	}

	$.ajax({
		type: 'POST',
		contentType: 'application/json',
		data: JSON.stringify(fileIds),
		url: 'statusUpdateBulkLotsId',
		success: function(success) {
			document.getElementById('loader').style.display="none";
			document.getElementById('refreshPage').classList.add('d-none');
					setContent(success);
					
					
		
		},
		error: function(error) {
		document.getElementById('loader').style.display="none";
			setContent("Something Went Wrong");
		}

	});


}



function setContent(content) {
	document.getElementById('authContentPara').innerHTML = content;
	document.getElementById('authModal').style.display = 'block';
}
