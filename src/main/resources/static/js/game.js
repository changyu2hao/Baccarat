document.addEventListener('DOMContentLoaded', function () {
    const form = document.getElementById('betForm');
    if (!form) return;

    const betInput = document.getElementById('betChoice');
    const buttons = document.querySelectorAll('.bet-btn');
    const preselected = form.dataset.selected;

    buttons.forEach(function (btn) {
        btn.addEventListener('click', function () {
            buttons.forEach(function (b) { b.classList.remove('selected'); });
            btn.classList.add('selected');
            betInput.value = btn.dataset.value;
        });
    });

    if (preselected) {
        buttons.forEach(function (btn) {
            if (btn.dataset.value === preselected) {
                btn.classList.add('selected');
                betInput.value = preselected;
            }
        });
    }

    form.addEventListener('submit', function (e) {
        if (!betInput.value) {
            e.preventDefault();
            alert(form.dataset.selectError || 'Please select a bet option');
        }
    });
});
