<!-- Common scripts -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>

<!-- Delegated handlers for data-* actions and confirmations -->
<script>
	(function(){
		const ctx = window.location.pathname.replace(/\/[^/]*$/,'');

		// click handlers (approve/return)
		document.addEventListener('click', function(e){
			const btn = e.target.closest('.borrow-action');
			if(!btn) return;
			const action = btn.dataset.action;
			const id = btn.dataset.id;

			if(action === 'approve'){
				const approved = btn.dataset.approved === 'true';
				if(confirm(approved ? '确定要批准这个借用申请吗？' : '确定要拒绝这个借用申请吗？')){
					window.location.href = (ctx || '') + '/borrow/approve?id=' + encodeURIComponent(id) + '&approved=' + approved;
				}
			} else if(action === 'return'){
				// call existing page-level function if present to show modal
				if(typeof window.returnEquipment === 'function'){
					window.returnEquipment(id);
				} else {
					// fallback: navigate directly to return endpoint
					if(confirm('确认归还？')){
						window.location.href = (ctx || '') + '/borrow/return?id=' + encodeURIComponent(id);
					}
				}
			}
		});

		// delegated change handler for select.filter-status
		document.addEventListener('change', function(e){
			const sel = e.target.closest('select.filter-status');
			if(!sel) return;
			const url = sel.dataset.url || '';
			const val = sel.value;
			if(val){
				window.location.href = url + '?status=' + encodeURIComponent(val);
			} else {
				window.location.href = url;
			}
		});

		// delegated confirm for forms with .confirm-delete
		document.addEventListener('submit', function(e){
			// confirm-delete (user deletion)
			const delForm = e.target.closest('form.confirm-delete');
			if(delForm){
				const username = delForm.dataset.username || '';
				if(!confirm('确定要删除用户 ' + username + ' 吗？此操作不可恢复。')){
					e.preventDefault();
				}
				return;
			}

			// confirm-action (generic confirm via data-message)
			const confForm = e.target.closest('form.confirm-action');
			if(confForm){
				const msg = confForm.dataset.message || '确定要继续此操作吗？';
				if(!confirm(msg)){
					e.preventDefault();
				}
			}
		}, true);
	})();
</script>
<!-- Page-specific scripts can be placed before including this footer -->
</body>
</html>
