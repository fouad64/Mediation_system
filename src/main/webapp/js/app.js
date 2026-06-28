// API Utility Functions

const API_BASE = '/api';

async function fetchJSON(url, options = {}) {
  try {
    const response = await fetch(url, options);

    // If unauthorized, redirect to login
    if (response.status === 401) {
      window.location.href = '/index.html';
      return null;
    }

    const data = await response.json();
    return { ok: response.ok, status: response.status, data };
  } catch (error) {
    console.error('Fetch error:', error);
    showToast('Network error occurred', 'error');
    return { ok: false, error };
  }
}

function showToast(message, type = 'info') {
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  
  // Choose icon based on type
  let iconName = 'info';
  if (type === 'success') iconName = 'check-circle';
  if (type === 'error') iconName = 'alert-triangle';
  if (type === 'warning') iconName = 'alert-circle';
  
  // Set content with lucide icon
  toast.innerHTML = `
    <i data-lucide="${iconName}"></i>
    <span>${message}</span>
  `;
  
  document.body.appendChild(toast);

  // Initialize icon if Lucide is loaded
  if (window.lucide) {
    window.lucide.createIcons({
      attrs: {
        class: 'toast-icon'
      },
      nameAttr: 'data-lucide'
    });
  }

  // Trigger animation
  setTimeout(() => toast.classList.add('show'), 10);

  // Remove after 3 seconds
  setTimeout(() => {
    toast.classList.remove('show');
    setTimeout(() => toast.remove(), 300);
  }, 3000);
}

// Modal handling
function openModal(modalId) {
  document.getElementById(modalId).classList.add('active');
}

function closeModal(modalId) {
  document.getElementById(modalId).classList.remove('active');
}

// Close modals when clicking outside
document.addEventListener('click', (e) => {
  if (e.target.classList.contains('modal-overlay')) {
    e.target.classList.remove('active');
  }
});

// Initialize Lucide icons on page load
document.addEventListener('DOMContentLoaded', () => {
  if (window.lucide) {
    window.lucide.createIcons();
  }
});
