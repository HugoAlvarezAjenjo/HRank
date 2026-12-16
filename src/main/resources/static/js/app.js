document.addEventListener('submit', (event) => {
    const message = event.target.dataset.confirm;
    if (message && !window.confirm(message)) {
        event.preventDefault();
    }
});

document.addEventListener('click', (event) => {
    if (event.target.closest('[data-print]')) {
        window.print();
    }
});

document.addEventListener('input', (event) => {
    const output = document.querySelector(`output[data-for="${event.target.id}"]`);
    if (output) {
        output.textContent = `${event.target.value}%`;
    }
});
