function setCode(code) {
  document.getElementById('personalCode').value = code;
}

function validate() {
  const code = document.getElementById('personalCode').value.trim();
  const amount = parseFloat(document.getElementById('loanAmount').value);
  const period = parseInt(document.getElementById('loanPeriod').value);

  if (!code) return 'Personal Code is required.';
  if (code.length !== 11) return 'Personal Code must be 11 signs.';
  if (isNaN(amount)) return 'Loan Amount is required.';
  if (amount < 2000 || amount > 10000) return 'Loan Amount must be between 2000 and 10000.';
  if (isNaN(period)) return 'Loan Period is required.';
  if (period < 12 || period > 60) return 'Loan Period must be between 12 and 60.';
  return null;
}

function showResponse(data, httpStatus, type) {
  const section = document.getElementById('response-section');
  const dot = document.getElementById('status-dot');
  const text = document.getElementById('status-text');
  const code = document.getElementById('http-code');
  const output = document.getElementById('json-output');

  section.style.display = 'block';
  dot.className = `status-dot ${type}`;
  text.className = `status-text ${type}`;
  code.textContent = `HTTP ${httpStatus}`;

  let message = '';

  if (type === 'approved') {
    text.textContent = 'APPROVED';
    message = `Loan approved: ${data.loanAmount}€ for ${data.loanPeriod} months.`;
  } else if (type === 'rejected') {
    text.textContent = 'REJECTED';
    message = `Requested loan cannot be approved.\n${data.reason}`;
  } else {
    text.textContent = 'ERROR';
    message = data.message || 'Something went wrong. Please check your input.';
  }

  output.textContent = message;
}

async function sendRequest() {
  const errEl = document.getElementById('validation-error');
  const btn = document.getElementById('submit-btn');

  errEl.style.display = 'none';

  const err = validate();
  if (err) {
    errEl.textContent = err;
    errEl.style.display = 'block';
    return;
  }

  const url = 'http://localhost:8080/api/loans';
  const body = {
    personalCode: document.getElementById('personalCode').value.trim(),
    loanAmount: parseFloat(document.getElementById('loanAmount').value),
    loanPeriod: parseInt(document.getElementById('loanPeriod').value),
  };

  btn.disabled = true;
  btn.classList.add('loading');

  try {
    const res = await fetch(url, {
      method: 'POST',
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify(body),
    });

    const data = await res.json().catch(() => ({error: 'Non-JSON response'}));

    if (res.status === 400) {
      showResponse(
          {
            status: data.status,
            message: data.message,
            errors: data.errors
          },
          res.status,
          'error'
      );
      return;
    }

    if (res.ok) {
      const type = data.status === 'APPROVED' ? 'approved' : 'rejected';
      showResponse(data, res.status, type);
    } else {
      showResponse(data, res.status, 'error');
    }

  } catch (e) {
    showResponse({error: e.message || 'Network error — is the API running?'}, 0, 'error');
  } finally {
    btn.disabled = false;
    btn.classList.remove('loading');
  }
}

document.addEventListener('keydown', e => {
  if (e.key === 'Enter') sendRequest();
});
