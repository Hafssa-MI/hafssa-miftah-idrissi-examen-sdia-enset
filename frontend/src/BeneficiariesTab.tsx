import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react'
import { beneficiaries, type Beneficiary, type BeneficiaryInput } from './api'

const EMPTY: BeneficiaryInput = { lastName: '', firstName: '', rib: '', type: 'PHYSICAL' }
const TYPE_LABELS: Record<string, string> = {
    PHYSICAL: 'Personne physique',
    LEGAL: 'Personne morale',
}

type Message = { type: 'ok' | 'error'; text: string } | null

const errorText = (e: unknown) => (e instanceof Error ? e.message : String(e))

export default function BeneficiariesTab() {
    const [items, setItems] = useState<Beneficiary[]>([])
    const [filter, setFilter] = useState('')
    const [form, setForm] = useState<BeneficiaryInput>(EMPTY)
    const [editingId, setEditingId] = useState<string | null>(null)
    const [message, setMessage] = useState<Message>(null)

    const load = async (f: string) => {
        try {
            setItems(await beneficiaries.list(f))
        } catch (e) {
            setMessage({ type: 'error', text: errorText(e) })
        }
    }

    useEffect(() => {
        load('')
    }, [])

    const submit = async (e: FormEvent) => {
        e.preventDefault()
        try {
            if (editingId) {
                await beneficiaries.update(editingId, form)
                setMessage({ type: 'ok', text: 'Bénéficiaire modifié' })
            } else {
                await beneficiaries.create(form)
                setMessage({ type: 'ok', text: 'Bénéficiaire créé' })
            }
            setForm(EMPTY)
            setEditingId(null)
            // la base de lecture est mise à jour par un événement : petit délai
            setTimeout(() => load(filter), 500)
        } catch (err) {
            setMessage({ type: 'error', text: errorText(err) })
        }
    }

    const edit = (b: Beneficiary) => {
        setEditingId(b.id)
        setForm({ lastName: b.lastName, firstName: b.firstName, rib: b.rib, type: b.type })
        setMessage(null)
    }

    const cancel = () => {
        setEditingId(null)
        setForm(EMPTY)
    }

    const change = (e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
        setForm({ ...form, [e.target.name]: e.target.value } as BeneficiaryInput)

    const physical = items.filter((b) => b.type === 'PHYSICAL').length
    const legal = items.filter((b) => b.type === 'LEGAL').length

    return (
        <section>
            <div className="cards">
                <div className="card">
                    <span className="card-label">Bénéficiaires</span>
                    <strong>{items.length}</strong>
                </div>
                <div className="card">
                    <span className="card-label">Personnes physiques</span>
                    <strong>{physical}</strong>
                </div>
                <div className="card">
                    <span className="card-label">Personnes morales</span>
                    <strong>{legal}</strong>
                </div>
            </div>

            {message && <div className={`alert ${message.type}`}>{message.text}</div>}

            <div className="panel">
                <h2>{editingId ? 'Modifier un bénéficiaire' : 'Nouveau bénéficiaire'}</h2>
                <form className="form" onSubmit={submit}>
                    <input name="lastName" placeholder="Nom" value={form.lastName} onChange={change} />
                    <input name="firstName" placeholder="Prénom" value={form.firstName} onChange={change} />
                    <input name="rib" placeholder="RIB (24 chiffres)" value={form.rib} onChange={change} />
                    <select name="type" value={form.type} onChange={change}>
                        <option value="PHYSICAL">Personne physique</option>
                        <option value="LEGAL">Personne morale</option>
                    </select>
                    <button type="submit" className="primary">
                        {editingId ? 'Enregistrer' : 'Créer'}
                    </button>
                    {editingId && (
                        <button type="button" onClick={cancel}>
                            Annuler
                        </button>
                    )}
                </form>
            </div>

            <div className="panel">
                <div className="panel-head">
                    <h2>Liste des bénéficiaires</h2>
                    <input
                        className="search"
                        placeholder="Rechercher par nom ou prénom"
                        value={filter}
                        onChange={(e) => {
                            setFilter(e.target.value)
                            load(e.target.value)
                        }}
                    />
                </div>
                <table>
                    <thead>
                    <tr>
                        <th>Nom</th>
                        <th>Prénom</th>
                        <th>RIB</th>
                        <th>Type</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    {items.map((b) => (
                        <tr key={b.id}>
                            <td>{b.lastName}</td>
                            <td>{b.firstName}</td>
                            <td className="mono">{b.rib}</td>
                            <td>
                  <span className={`badge ${b.type === 'LEGAL' ? 'badge-legal' : 'badge-physical'}`}>
                    {TYPE_LABELS[b.type] || b.type}
                  </span>
                            </td>
                            <td>
                                <button onClick={() => edit(b)}>Modifier</button>
                            </td>
                        </tr>
                    ))}
                    {items.length === 0 && (
                        <tr>
                            <td colSpan={5} className="empty">
                                Aucun bénéficiaire
                            </td>
                        </tr>
                    )}
                    </tbody>
                </table>
            </div>
        </section>
    )
}