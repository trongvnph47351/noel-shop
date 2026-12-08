// Tăng / giảm số lượng, tự gửi form khi đổi lựa chọn, hỏi lại trước khi hủy đơn.
(function () {
  document.addEventListener('click', function (e) {
    var btn = e.target.closest('[data-step]');
    if (!btn) return;
    var input = btn.parentNode.querySelector('input');
    var min = input.min === '' ? 0 : +input.min;
    var max = input.max === '' ? 999 : +input.max;
    var value = Math.min(max, Math.max(min, (+input.value || 0) + (+btn.dataset.step)));
    if (value === +input.value) return;
    input.value = value;
    var form = input.closest('form[data-autosubmit]');
    if (form) form.submit();
  });

  document.addEventListener('change', function (e) {
    var el = e.target;
    if (el.matches('select[data-autosubmit]')) el.form.submit();
    if (el.matches('form[data-autosubmit] input[type=number]')) el.form.submit();
  });

  document.addEventListener('submit', function (e) {
    var msg = e.target.getAttribute('data-confirm');
    if (msg && !window.confirm(msg)) e.preventDefault();
  });
})();
