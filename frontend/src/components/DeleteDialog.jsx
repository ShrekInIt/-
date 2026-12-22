import {useState} from 'react';
import {AlertTriangle} from 'lucide-react';
import {entities} from '../lib/entities.js';
import {Modal} from './UI.jsx';

export default function DeleteDialog({kind, item, onClose, onDeleted}) {
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState(null);
    const config = entities[kind];

    async function remove() {
        setBusy(true);
        try {
            await config.api.remove(item.id);
            onDeleted();
        } catch (failure) {
            setError(failure);
        } finally {
            setBusy(false);
        }
    }

    return <Modal title="Удалить запись?" onClose={onClose} busy={busy}>
        <div className="modal-body"><span className="danger-icon"><AlertTriangle size={26}/></span>
            <p>«{item[config.nameField]}» будет удалена. Это действие нельзя отменить.</p>{kind !== 'tasks' &&
                <p className="muted">Если с записью связаны задачи, сначала удалите их или выберите для них
                    другой {kind === 'projects' ? 'проект' : 'состав команды'}.</p>}{error &&
                <div className="inline-error" role="alert">{error.message}</div>}</div>
        <div className="modal-footer">
            <button className="button secondary" onClick={onClose} disabled={busy}>Отмена</button>
            <button className="button danger" onClick={remove} disabled={busy}>{busy ? 'Удаляем…' : 'Удалить'}</button>
        </div>
    </Modal>;
}
