<!-- Reusable Confirmation Modal -->
<div id="confirmModal" class="fixed inset-0 z-50 hidden items-center justify-center overflow-y-auto bg-slate-900/50 backdrop-blur-xs p-4">
    <div class="relative w-full max-w-md transform overflow-hidden rounded-2xl bg-white p-6 text-left shadow-xl transition-all">
        <div class="flex items-center gap-4">
            <div id="modalIconContainer" class="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-rose-100 text-rose-600">
                <svg id="modalIconAlert" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                </svg>
            </div>
            <div>
                <h3 id="modalTitle" class="text-lg font-semibold text-slate-900">Confirm Action</h3>
                <p id="modalDescription" class="mt-1 text-sm text-slate-500">Are you sure you want to proceed with this action?</p>
            </div>
        </div>

        <div class="mt-6 flex items-center justify-end gap-3">
            <button type="button" onclick="closeConfirmModal()"
                    class="rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 focus:outline-hidden transition">
                Cancel
            </button>
            <form id="confirmModalForm" method="POST" action="">
                @csrf
                <input type="hidden" name="_method" id="confirmModalMethod" value="DELETE">
                <button type="submit" id="modalConfirmBtn"
                        class="rounded-xl bg-rose-600 px-4 py-2 text-sm font-semibold text-white shadow-xs hover:bg-rose-700 focus:outline-hidden transition">
                    Confirm Delete
                </button>
            </form>
        </div>
    </div>
</div>

<!-- Reusable Reason Modal (reject / decline with a written reason) -->
<div id="reasonModal" class="fixed inset-0 z-50 hidden items-center justify-center overflow-y-auto bg-slate-900/50 backdrop-blur-xs p-4">
    <div class="relative w-full max-w-md transform overflow-hidden rounded-2xl bg-white p-6 text-left shadow-xl transition-all">
        <div class="flex items-start gap-4">
            <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-amber-100 text-amber-600">
                <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                </svg>
            </div>
            <div class="min-w-0">
                <h3 id="reasonModalTitle" class="text-lg font-semibold text-slate-900">Decline Request</h3>
                <p id="reasonModalDescription" class="mt-1 text-sm text-slate-500">Tell the user why this request is declined.</p>
            </div>
        </div>

        <form id="reasonModalForm" method="POST" action="" class="mt-5">
            @csrf
            <label for="reasonModalInput" class="text-[11px] font-semibold uppercase tracking-wider text-slate-500">Reason (min. 10 characters)</label>
            <textarea id="reasonModalInput" name="rejection_reason" rows="3" required minlength="10"
                      class="mt-1.5 w-full rounded-xl border border-slate-200 bg-slate-50/50 px-3 py-2 text-sm text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition"
                      placeholder="e.g. Photos of the cinema are missing."></textarea>

            <div class="mt-5 flex items-center justify-end gap-3">
                <button type="button" onclick="closeReasonModal()"
                        class="rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 focus:outline-hidden transition">
                    Cancel
                </button>
                <button type="submit"
                        class="rounded-xl bg-rose-600 px-4 py-2 text-sm font-semibold text-white shadow-xs hover:bg-rose-700 focus:outline-hidden transition">
                    Submit
                </button>
            </div>
        </form>
    </div>
</div>

<script>
    function openConfirmModal(actionUrl, title = 'Confirm Delete', message = 'Are you sure you want to delete this item? This action cannot be undone.', buttonText = 'Delete', isDanger = true, method = 'DELETE') {
        const modal = document.getElementById('confirmModal');
        const form = document.getElementById('confirmModalForm');
        const modalTitle = document.getElementById('modalTitle');
        const modalDesc = document.getElementById('modalDescription');
        const confirmBtn = document.getElementById('modalConfirmBtn');
        const methodInput = document.getElementById('confirmModalMethod');
        const iconContainer = document.getElementById('modalIconContainer');

        form.action = actionUrl;
        modalTitle.textContent = title;
        modalDesc.textContent = message;
        confirmBtn.textContent = buttonText;
        methodInput.value = method;

        if (isDanger) {
            confirmBtn.className = 'rounded-xl bg-rose-600 px-4 py-2 text-sm font-semibold text-white shadow-xs hover:bg-rose-700 focus:outline-hidden transition';
            iconContainer.className = 'flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-rose-100 text-rose-600';
        } else {
            confirmBtn.className = 'rounded-xl bg-slate-900 px-4 py-2 text-sm font-semibold text-white shadow-xs hover:bg-slate-800 focus:outline-hidden transition';
            iconContainer.className = 'flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-blue-100 text-blue-600';
        }

        modal.classList.remove('hidden');
        modal.classList.add('flex');
    }

    function closeConfirmModal() {
        const modal = document.getElementById('confirmModal');
        modal.classList.add('hidden');
        modal.classList.remove('flex');
    }

    function openReasonModal(actionUrl, title = 'Decline Request', message = 'Tell the user why this request is declined.') {
        const modal = document.getElementById('reasonModal');
        if (!modal) return;
        document.getElementById('reasonModalForm').action = actionUrl;
        document.getElementById('reasonModalTitle').textContent = title;
        document.getElementById('reasonModalDescription').textContent = message;
        document.getElementById('reasonModalInput').value = '';
        modal.classList.remove('hidden');
        modal.classList.add('flex');
        setTimeout(() => document.getElementById('reasonModalInput')?.focus(), 50);
    }

    function closeReasonModal() {
        const modal = document.getElementById('reasonModal');
        if (!modal) return;
        modal.classList.add('hidden');
        modal.classList.remove('flex');
    }

    window.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') {
            closeConfirmModal();
            if (typeof closeReasonModal === 'function') closeReasonModal();
        }
    });
</script>
