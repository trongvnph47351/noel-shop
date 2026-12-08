// Trang quản trị: hỏi lại trước khi hủy, và kiểm tra đơn mới mỗi 15 giây.
(function () {
  document.addEventListener('submit', function (e) {
    var msg = e.target.getAttribute('data-confirm');
    if (msg && !window.confirm(msg)) e.preventDefault();
  });

  var known = +document.body.dataset.latest || 0;
  var banner = document.getElementById('new-orders');
  var badge = document.getElementById('pending-badge');
  var baseTitle = document.title;
  if (!banner) return;

  function poll() {
    fetch('/admin/api/stats', { credentials: 'same-origin', cache: 'no-store' })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (s) {
        if (!s) return;
        if (badge) {
          badge.textContent = s.pending;
          badge.hidden = s.pending === 0;
        }
        if (s.latest > known) {
          var n = s.latest - known;
          banner.querySelector('span').textContent = 'Có ' + n + ' đơn hàng mới vừa được đặt.';
          banner.hidden = false;
          document.title = '(' + n + ' đơn mới) ' + baseTitle;
        }
      })
      .catch(function () {});
  }
  setInterval(poll, 15000);
})();

// Xem trước ảnh ngay khi chọn file, trước khi lưu.
document.addEventListener('change', function (e) {
  var input = e.target;
  if (!input.matches || !input.matches('input[type=file][data-preview]') || !input.files || !input.files[0]) return;
  var img = document.getElementById(input.dataset.preview);
  var file = input.files[0];
  if (file.size > 5 * 1024 * 1024) {
    alert('Ảnh lớn hơn 5 MB. Hãy chọn ảnh nhỏ hơn.');
    input.value = '';
    return;
  }
  if (img) img.src = URL.createObjectURL(file);
  var label = input.closest('label');
  if (label && label.firstChild && label.firstChild.nodeType === 3) label.firstChild.textContent = file.name;
});
