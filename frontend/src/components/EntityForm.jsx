import {useState} from 'react';
import {LoaderCircle} from 'lucide-react';
import {entities, priorities, today} from '../lib/entities.js';
import {projectsApi} from '../services/projects.js';
import {teamsApi} from '../services/teams.js';
import {useRequest} from '../hooks/useRequest.js';
import {ErrorState, Loading, Modal} from './UI.jsx';

export default function EntityForm({kind, item, onClose, onSaved}) {
    const config = entities[kind];
    const [values, setValues] = useState(() => ({
        [config.nameField]: item?.[config.nameField] || '',
        description: item?.description || '',
        ...(kind === 'projects' ? {status: item?.status || 'PLANNED'} : {}),
        ...(kind === 'tasks' ? {
            status: item?.status || 'TODO', priority: item?.priority || 'MEDIUM',
            dueDate: item?.dueDate || today(), projectId: item?.projectId || '', teamId: item?.teamId || '',
        } : {}),
    }));
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState(null);
    const options = useRequest((signal) => kind === 'tasks'
        ? Promise.all([projectsApi.list({}, signal), teamsApi.list({}, signal)])
        : Promise.resolve([[], []]), [kind]);
    const update = (event) => {
        const {name, value} = event.target;
        setValues((old) => ({...old, [name]: value}));
        setError(null);
    };
    const fieldError = (name) => error?.fieldErrors?.[name];

    async function submit(event) {
        event.preventDefault();
        setBusy(true);
        setError(null);
        const payload = Object.fromEntries(Object.entries(values).map(([key, value]) =>
            [key, typeof value === 'string' ? value.trim() : value]));
        if (!payload[config.nameField] || !payload.description) {
            setError({message: 'Название и описание не должны состоять из пробелов.'});
            setBusy(false);
            return;
        }
        try {
            const saved = item ? await config.api.update(item.id, payload) : await config.api.create(payload);
            onSaved(saved);
        } catch (failure) {
            setError(failure);
        } finally {
            setBusy(false);
        }
    }

    const [projects, teams] = options.data || [[], []];
    const hasRelations = kind !== 'tasks' || (projects.length > 0 && teams.length > 0);
    return <Modal title={item ? config.edit : config.create} onClose={onClose} busy={busy}>
        <form onSubmit={submit}>
            <div className="modal-body">
                {options.loading ? <Loading/> : options.error ?
                    <ErrorState error={options.error} retry={options.reload}/> : <>
                        {kind === 'tasks' && !hasRelations &&
                            <div className="inline-error">Для создания задачи сначала добавьте хотя бы один проект и
                                одну команду.</div>}
                        <label className="field">Название <span>*</span>
                            <input autoFocus name={config.nameField} value={values[config.nameField]} onChange={update}
                                   required minLength={3} maxLength={kind === 'tasks' ? 255 : 100}
                                   placeholder={kind === 'tasks' ? 'Что нужно сделать?' : kind === 'teams' ? 'Например, команда разработки' : 'Например, мобильное приложение'}
                                   aria-invalid={!!fieldError(config.nameField)}/>
                            {fieldError(config.nameField) &&
                                <small className="field-error">{fieldError(config.nameField)}</small>}
                        </label>
                        <label className="field">Описание <span>*</span>
                            <textarea name="description" value={values.description} onChange={update} required
                                      maxLength={1000} rows={4} placeholder="Добавьте детали и контекст…"
                                      aria-invalid={!!fieldError('description')}/>
                            <small className="field-hint">{values.description.length} / 1000</small>
                            {fieldError('description') &&
                                <small className="field-error">{fieldError('description')}</small>}
                        </label>
                        {config.statuses && <div className="form-grid">
                            <label className="field">Статус<select name="status" value={values.status}
                                                                   onChange={update}>{Object.entries(config.statuses).map(([value, label]) =>
                                <option key={value} value={value}>{label}</option>)}</select></label>
                            {kind === 'tasks' &&
                                <label className="field">Приоритет<select name="priority" value={values.priority}
                                                                          onChange={update}>{Object.entries(priorities).map(([value, label]) =>
                                    <option key={value} value={value}>{label}</option>)}</select></label>}
                        </div>}
                        {kind === 'tasks' && <>
                            <div className="form-grid">
                                <label className="field">Проект <span>*</span><select name="projectId" required
                                                                                      value={values.projectId}
                                                                                      onChange={update}>
                                    <option value="">Выберите проект</option>
                                    {projects.map((project) => <option key={project.id}
                                                                       value={project.id}>{project.name}</option>)}
                                </select></label>
                                <label className="field">Команда <span>*</span><select name="teamId" required
                                                                                       value={values.teamId}
                                                                                       onChange={update}>
                                    <option value="">Выберите команду</option>
                                    {teams.map((team) => <option key={team.id} value={team.id}>{team.name}</option>)}
                                </select></label>
                            </div>
                            <label className="field">Срок выполнения <span>*</span><input type="date" name="dueDate"
                                                                                          value={values.dueDate}
                                                                                          min={today()} required
                                                                                          onChange={update}/>{fieldError('dueDate') &&
                                <small className="field-error">{fieldError('dueDate')}</small>}</label>
                            {values.dueDate < today() &&
                                <p className="inline-error">Текущий срок в прошлом. Сервер требует выбрать сегодняшнюю
                                    или будущую дату для сохранения.</p>}
                        </>}
                    </>}
                {error && <div className="inline-error"
                               role="alert">{error.message}{Object.entries(error.fieldErrors || {}).filter(([name]) => !['name', 'title', 'description', 'dueDate'].includes(name)).map(([name, message]) =>
                    <p key={name}>{message}</p>)}</div>}
            </div>
            <div className="modal-footer">
                <button type="button" className="button secondary" disabled={busy} onClick={onClose}>Отмена</button>
                <button className="button primary"
                        disabled={busy || options.loading || !!options.error || !hasRelations}>{busy &&
                    <LoaderCircle size={17} className="spin"/>}{busy ? 'Сохраняем…' : 'Сохранить'}</button>
            </div>
        </form>
    </Modal>;
}
