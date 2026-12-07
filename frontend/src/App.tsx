import { useState } from 'react'
import BeneficiariesTab from './BeneficiariesTab'

const TABS = [{ id: 'beneficiaries', label: 'Bénéficiaires' }]

export default function App() {
  const [tab, setTab] = useState('beneficiaries')

  return (
      <div className="app">
        <header className="topbar">
          <h1>Banque POC</h1>
          <span>Bénéficiaires et virements</span>
        </header>

        <nav className="tabs">
          {TABS.map((t) => (
              <button
                  key={t.id}
                  className={tab === t.id ? 'tab active' : 'tab'}
                  onClick={() => setTab(t.id)}
              >
                {t.label}
              </button>
          ))}
        </nav>

        <main>{tab === 'beneficiaries' && <BeneficiariesTab />}</main>
      </div>
  )
}