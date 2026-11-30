const notice = document.getElementById('notice');
const confirmDialog = document.getElementById('confirm');

function showNotice(title, text) {
    notice.querySelector('h2').textContent = title;
    notice.querySelector('p').textContent = text;
    notice.showModal();
}

function ask(text) {
    confirmDialog.querySelector('p').textContent = text;
    confirmDialog.returnValue = '';
    confirmDialog.showModal();
    return new Promise(resolve => {
        confirmDialog.addEventListener('close', () => resolve(confirmDialog.returnValue === 'yes'), {once: true});
    });
}

function openDialogs() {
    document.querySelectorAll('dialog[data-open]').forEach(dialog => dialog.showModal());
}

async function load(url, options) {
    let response;
    let page;
    try {
        response = await fetch(url, options);
        page = new DOMParser().parseFromString(await response.text(), 'text/html');
    } catch (error) {
        showNotice('Нет связи с сервером', 'Проверьте подключение и повторите действие.');
        return;
    }
    if (!response.ok) {
        const title = page.querySelector('h1');
        const text = page.querySelector('.error-text');
        showNotice(title ? title.textContent : 'Ошибка ' + response.status,
            text ? text.textContent : 'Обновите страницу и повторите действие.');
        return;
    }
    if (new URL(response.url).pathname === '/login') {
        location.href = response.url;
        return;
    }
    document.title = page.title;
    ['header', 'main'].forEach(tag => {
        document.querySelector(tag).innerHTML = page.querySelector(tag).innerHTML;
    });
    if (response.url !== location.href) {
        history.pushState(null, '', response.url);
    }
    openDialogs();
}

function send(form) {
    const data = new URLSearchParams(new FormData(form));
    if (form.method === 'post') {
        load(form.action, {method: 'POST', body: data});
    } else {
        load(form.action + '?' + data);
    }
}

function fillForm(form, data) {
    [...form.elements].filter(field => field.name && field.type !== 'hidden').forEach(field => {
        if (field.type === 'checkbox') {
            field.checked = (data[field.name] || '').split(',').includes(field.value);
        } else {
            field.value = data[field.name] || '';
        }
    });
    form.querySelectorAll('.error').forEach(error => error.remove());
    form.querySelectorAll('.invalid').forEach(field => field.classList.remove('invalid'));
}

document.addEventListener('submit', async event => {
    const form = event.target;
    const method = event.submitter && event.submitter.getAttribute('formmethod') || form.getAttribute('method');
    if (method === 'dialog' || !form.closest('main')) {
        return;
    }
    event.preventDefault();
    if (!form.dataset.confirm || await ask(form.dataset.confirm)) {
        send(form);
    }
});

document.addEventListener('click', event => {
    const button = event.target.closest('[data-dialog]');
    if (button) {
        const dialog = document.getElementById(button.dataset.dialog);
        const form = dialog.querySelector('form');
        form.setAttribute('action', button.dataset.action);
        dialog.querySelector('h2').textContent = button.dataset.heading;
        fillForm(form, button.dataset);
        dialog.showModal();
        return;
    }
    const link = event.target.closest('main a');
    if (link && link.origin === location.origin) {
        event.preventDefault();
        load(link.href);
    }
});

window.addEventListener('popstate', () => load(location.href));

openDialogs();
