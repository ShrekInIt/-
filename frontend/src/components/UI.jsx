import {useEffect, useRef} from 'react';
import {AlertCircle, ChevronLeft, ChevronRight, FolderOpen, LoaderCircle, X} from 'lucide-react';

export function Badge({value, labels}) {
    return <span className={`badge badge-${value?.toLowerCase() || 'neutral'}`}><i/>{labels?.[value] || value}</span>;
}

export function Loading() {
    return <div className="state" role="status"><LoaderCircle className="spin" size={25}/><span>Загружаем данные…</span>
    </div>;
}

export function ErrorState({error, retry}) {
    return <div className="error-state" role="alert"><AlertCircle size={23}/>
        <div><strong>Не удалось загрузить данные</strong><p>{error?.message || 'Повторите попытку.'}</p>{retry &&
            <button className="button secondary" onClick={retry}>Повторить</button>}</div>
    </div>;
}

export function EmptyState({
                               title = 'Пока ничего нет',
                               description = 'Добавьте первую запись, чтобы начать работу.',
                               children
                           }) {
    return <div className="state"><span className="empty-icon"><FolderOpen size={28}/></span><h3>{title}</h3>
        <p>{description}</p>{children}</div>;
}

export function Modal({title, onClose, children, busy = false}) {
    const ref = useRef(null);
    const initialFocus = useRef(document.activeElement);
    useEffect(() => {
        const node = ref.current;
        node.showModal();
        return () => {
            node.close();
            initialFocus.current?.focus?.();
        };
    }, []);
    return <dialog ref={ref} className="modal" aria-labelledby="modal-title"
                   onCancel={(event) => {
                       event.preventDefault();
                       if (!busy) onClose();
                   }}
                   onClick={(event) => {
                       if (event.target === ref.current && !busy) onClose();
                   }}>
        <div className="modal-header"><h2 id="modal-title">{title}</h2>
            <button className="icon-button" aria-label="Закрыть" disabled={busy} onClick={onClose}><X size={21}/>
            </button>
        </div>
        {children}
    </dialog>;
}

export function Pagination({data, page, size, onPage, onSize}) {
    if (!data) return null;
    const first = data.totalElements ? data.page * data.size + 1 : 0;
    const last = Math.min((data.page + 1) * data.size, data.totalElements);
    return <div className="pagination">
        <span>{first}–{last} из {data.totalElements}</span>
        <div className="pagination-controls">
            <label>На странице <select aria-label="Записей на странице" value={size}
                                       onChange={(event) => onSize(Number(event.target.value))}>{[6, 10, 20, 50].map((value) =>
                <option key={value}>{value}</option>)}</select></label>
            <button className="icon-button" aria-label="Предыдущая страница" disabled={page === 0}
                    onClick={() => onPage(page - 1)}><ChevronLeft size={18}/></button>
            <span className="page-number">{page + 1} / {Math.max(1, data.totalPages)}</span>
            <button className="icon-button" aria-label="Следующая страница" disabled={page + 1 >= data.totalPages}
                    onClick={() => onPage(page + 1)}><ChevronRight size={18}/></button>
        </div>
    </div>;
}
