/**
 * 
 */
function getRechercherTransactionCode() {
	var value = prompt("Veillez entrer le code de la Transaction : ");
	if (value !== null) {
		document.getElementById('listForm:codeTransactionRecherche').value = value;
		return true;
	}
	return false;
}

function fetchBankUsers() {
	try {
		const apiUrl = 'https://localhost:8443/M2iBank-Web/api/users';
		fetch(apiUrl)
			.then(response => {
				if (!response.ok) {
					throw new Error(`HTTP error! status: ${response.status}`);
				}
				return response.json();
			})
			.then(data => {
				document.getElementById('restForm:apiResult').textContent = JSON.stringify(data, null, 2);
			})
			.catch(error => {
				console.error('Error fetching API data:', error);
				document.getElementById('restForm:apiResult').textContent = 'Failed to load data: ' + error.message;
			});
	} catch (error) {
		console.error('Error fetching data:', error);
		document.getElementById('restForm:apiResult').textContent = 'Exception to load data: ' + error.message;
	}
	return false;
}

function fetchBankUserWithId() {
	try {
		var id = prompt("Veillez entrer l'Id de l'Utilisateur à Rechercher : ");
		if (id !== '') {
			const apiUrl = 'https://localhost:8443/M2iBank-Web/api/users/' + id;
			fetch(apiUrl)
				.then(response => {
					if (!response.ok) {
						throw new Error(`HTTP error! status: ${response.status}`);
					}
					return response.json();
				})
				.then(data => {
					document.getElementById('restForm:apiResult').textContent = JSON.stringify(data, null, 2);
				})
				.catch(error => {
					console.error('Error fetching API data:', error);
					document.getElementById('restForm:apiResult').textContent = 'Failed to load data: ' + error.message;
				});
		} else {
			document.getElementById('restForm:apiResult').textContent = 'Id Utilisateur manquant !';
		}
	} catch (error) {
		console.error('Error fetching data:', error);
		document.getElementById('restForm:apiResult').textContent = 'Exception to load data: ' + error.message;
	}
	return false;
}

function fetchBankUsersCount() {
	try {
		const apiUrl = 'https://localhost:8443/M2iBank-Web/api/users/count';
		fetch(apiUrl)
			.then(response => {
				if (!response.ok) {
					throw new Error(`HTTP error! status: ${response.status}`);
				}
				return response.text();
			})
			.then(data => {
				document.getElementById('restForm:apiResult').textContent = data;
			})
			.catch(error => {
				console.error('Error fetching API data:', error);
				document.getElementById('restForm:apiResult').textContent = 'Failed to load data: ' + error.message;
			});
	} catch (error) {
		console.error('Error fetching data:', error);
		document.getElementById('restForm:apiResult').textContent = 'Exception to load data: ' + error.message;
	}
	return false;
}

function deleteBankUserWithId() {
	try {
		var id = prompt("Veillez entrer l'Id de l'Utilisateur à Supprimer : ");
		if (id !== '') {
			let result = confirm("Id de l'Utilisateur : " + id + "\n\n" + "Voulez-vous vraiment Supprimer ?");
			if (result) {
				const apiUrl = 'https://localhost:8443/M2iBank-Web/api/users/' + id;
				fetch(apiUrl, { method: 'DELETE' })
					.then(response => {
						if (!response.ok) {
							throw new Error(`HTTP error! status: ${response.status}`);
						}
						return response.text();
					})
					.then(data => {
						document.getElementById('restForm:apiResult').textContent = data;
					})
					.catch(error => {
						console.error('Error fetching API data:', error);
						document.getElementById('restForm:apiResult').textContent = 'Failed to load data: ' + error.message;
					});
			}
		} else {
			document.getElementById('restForm:apiResult').textContent = 'Id Utilisateur manquant !';
		}
	} catch (error) {
		console.error('Error fetching data:', error);
		document.getElementById('restForm:apiResult').textContent = 'Exception to load data: ' + error.message;
	}
	return false;
}

function addBankUser() {
	try {
		var login = prompt("Veillez entrer le Nom d'Utilisateur : ");
		var mdp = prompt("Veillez entrer le Mot de passe : ");
		if (login !== '' || mdp !== '') {
			let result = confirm("Nom d'Utilisateur : " + login + "\n" + "Mot de passe : " + mdp + "\n\n" + "Voulez-vous vraiment Enregistrer ?");
			if (result) {
				const newUser = {
					login: login,
					mdp: mdp
				};
				const newUserJsonString = JSON.stringify(newUser);
				const apiUrl = 'https://localhost:8443/M2iBank-Web/api/users';
				fetch(apiUrl, {
					method: 'POST',
					headers: {
						"Content-Type": "application/json"
					},
					body: newUserJsonString
				})
					.then(response => {
						if (!response.ok) {
							throw new Error(`HTTP error! status: ${response.status}`);
						}
						return response.text();
					})
					.then(data => {
						document.getElementById('restForm:apiResult').textContent = data;
					})
					.catch(error => {
						console.error('Error fetching API data:', error);
						document.getElementById('restForm:apiResult').textContent = 'Failed to load data: ' + error.message;
					});
			}
		} else {
			document.getElementById('restForm:apiResult').textContent = 'Login et/ou Mot de passe manquant !';
		}
	} catch (error) {
		console.error('Error fetching data:', error);
		document.getElementById('restForm:apiResult').textContent = 'Exception to load data: ' + error.message;
	}
	return false;
}

function editBankUser() {
	try {
		var id = prompt("Veillez entrer l'Id de l'Utilisateur à Modifier : ");
		var login = prompt("Veillez entrer le Nouveau Nom d'Utilisateur : ");
		var mdp = prompt("Veillez entrer le Nouveau Mot de passe : ");
		if (id !== '' || login !== '' || mdp !== '') {
			let result = confirm("Id Utilisateur : " + id + "\n" + "Nouveau Nom d'Utilisateur : " + login + "\n" + "Nouveau Mot de passe : " + mdp + "\n\n" + "Voulez-vous vraiment Modifier ?");
			if (result) {
				const editUser = {
					idutilisateur: id,
					login: login,
					mdp: mdp
				};
				const editUserJsonString = JSON.stringify(editUser);
				const apiUrl = 'https://localhost:8443/M2iBank-Web/api/users';
				fetch(apiUrl, {
					method: 'PUT',
					headers: {
						"Content-Type": "application/json"
					},
					body: editUserJsonString
				})
					.then(response => {
						if (!response.ok) {
							throw new Error(`HTTP error! status: ${response.status}`);
						}
						return response.text();
					})
					.then(data => {
						document.getElementById('restForm:apiResult').textContent = data;
					})
					.catch(error => {
						console.error('Error fetching API data:', error);
						document.getElementById('restForm:apiResult').textContent = 'Failed to load data: ' + error.message;
					});
			}
		} else {
			document.getElementById('restForm:apiResult').textContent = 'Id et/ou Login et/ou Mot de passe manquant !';
		}
	} catch (error) {
		console.error('Error fetching data:', error);
		document.getElementById('restForm:apiResult').textContent = 'Exception to load data: ' + error.message;
	}
	return false;
}