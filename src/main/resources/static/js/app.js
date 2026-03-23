document.addEventListener("DOMContentLoaded", () => {
    const dialog = document.querySelector("[data-delete-dialog]");
    if (!(dialog instanceof HTMLDialogElement)) {
        return;
    }

    const confirmButton = dialog.querySelector("[data-dialog-confirm]");
    const courseNameNode = dialog.querySelector("[data-delete-course-name]");
    const closeButtons = dialog.querySelectorAll("[data-dialog-close]");
    let pendingForm = null;

    const closeDialog = () => {
        pendingForm = null;
        if (courseNameNode) {
            courseNameNode.textContent = "học phần này";
        }
        dialog.close();
    };

    document.querySelectorAll("[data-delete-trigger]").forEach((button) => {
        button.addEventListener("click", () => {
            const form = button.closest("form");
            if (!(form instanceof HTMLFormElement)) {
                return;
            }

            if (typeof dialog.showModal !== "function") {
                if (window.confirm("Bạn chắc chắn muốn xóa học phần này?")) {
                    form.submit();
                }
                return;
            }

            pendingForm = form;
            if (courseNameNode) {
                courseNameNode.textContent = button.getAttribute("data-course-name") || "học phần này";
            }
            dialog.showModal();
        });
    });

    closeButtons.forEach((button) => {
        button.addEventListener("click", closeDialog);
    });

    dialog.addEventListener("click", (event) => {
        const target = event.target;
        if (target === dialog) {
            closeDialog();
        }
    });

    dialog.addEventListener("cancel", (event) => {
        event.preventDefault();
        closeDialog();
    });

    confirmButton?.addEventListener("click", () => {
        if (pendingForm) {
            pendingForm.submit();
        }
    });
});
