(() => {
    'use strict';
    const form = document.getElementById('reset-form');
    const rows = [...form.querySelectorAll('.roster-row')];
    const name = document.getElementById('filter-name');
    const program = document.getElementById('filter-program');
    const position = document.getElementById('filter-position');
    const dialog = document.getElementById('confirm-reset');
    const error = document.getElementById('reset-error');

    function filterRows() {
        const query = name.value.trim().toLocaleLowerCase();
        rows.forEach(row => {
            row.hidden = !row.dataset.name.toLocaleLowerCase().includes(query)
                || (program.value !== '' && !row.dataset.programs.split(',').includes(program.value))
                || (position.value !== '' && !row.dataset.positions.split('|').includes(position.value));
        });
        document.getElementById('roster-count').textContent =
            `Showing ${rows.filter(row => !row.hidden).length} of ${rows.length} staff. Hidden rows keep their choices.`;
    }

    function reviewReset() {
        if (!form.reportValidity()) return;
        let returning = 0, newcomers = 0, excluded = 0, eligible = 0;
        // Count every row, including those hidden by a filter; never disable their inputs.
        rows.forEach(row => {
            const choice = row.querySelector('input:checked')?.value;
            if (choice === 'RETURNING') returning++;
            if (choice === 'NEW') newcomers++;
            if (choice === 'NOT_CONTINUING') excluded++;
            if (choice !== 'NOT_CONTINUING' && Number(row.dataset.points) >= 125) eligible++;
        });
        const total = returning + newcomers;
        error.hidden = total > 0;
        if (total === 0) {
            error.textContent = 'Choose at least one returning staff member or new hire.';
            return;
        }
        const term = document.getElementById('term');
        document.getElementById('confirm-question').textContent =
            `Reset ${total} staff for ${term.options[term.selectedIndex].text} ${document.getElementById('year').value}?`;
        document.getElementById('confirm-detail').textContent =
            `${returning} returning at 70, ${newcomers} new hires at 65, ${excluded} not continuing.`;
        document.getElementById('eligibility-warning').textContent =
            `${eligible} selected staff currently have 125 or more points.`;
        document.getElementById('save-reset').textContent = `Yes, reset ${total} staff`;
        dialog.showModal();
    }

    [name, program, position].forEach(control => control.addEventListener('input', filterRows));
    document.getElementById('clear-filters').addEventListener('click', () => {
        name.value = ''; program.value = ''; position.value = ''; filterRows();
    });
    document.getElementById('review-reset').addEventListener('click', reviewReset);
    document.getElementById('cancel-reset').addEventListener('click', () => dialog.close());
    form.addEventListener('submit', event => {
        if (event.submitter?.id !== 'save-reset') {
            event.preventDefault();
            reviewReset();
        }
    });
    filterRows();
})();
