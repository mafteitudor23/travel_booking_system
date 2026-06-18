import React, { useState } from 'react'
import { TripService } from '../service/tripService'
import TripTable from './TripTable'
import styles from './Panel.module.css'
import formStyles from './Form.module.css'

export default function SearchPanel() {
  const [attraction, setAttraction] = useState('')
  const [fromTime,   setFromTime]   = useState('00:00')
  const [toTime,     setToTime]     = useState('23:59')
  const [results,    setResults]    = useState(null)

  async function handleSearch() {
    const found = await TripService.searchTrips(attraction, fromTime, toTime)
    setResults(found)
  }

  function handleClear() {
    setAttraction('')
    setFromTime('00:00')
    setToTime('23:59')
    setResults(null)
  }

  return (
    <div className={styles.panel}>
      <div className={styles.header}>
        <span className={styles.title}>
          Search Trips
          {results !== null && <span className={styles.count}>{results.length}</span>}
        </span>
      </div>

      <div className={formStyles.form}>
        <div className={formStyles.field}>
          <label>Attraction</label>
          <input
            type="text"
            placeholder="e.g. Peles Castle"
            value={attraction}
            onChange={e => setAttraction(e.target.value)}
            onKeyDown={e => e.key === 'Enter' && handleSearch()}
          />
        </div>
        <div className={formStyles.field}>
          <label>From</label>
          <input type="time" value={fromTime} onChange={e => setFromTime(e.target.value)} />
        </div>
        <div className={formStyles.field}>
          <label>To</label>
          <input type="time" value={toTime} onChange={e => setToTime(e.target.value)} />
        </div>
        <div className={formStyles.actions}>
          <button className={formStyles.btnPrimary} onClick={handleSearch}>Search</button>
          <button className={formStyles.btnGhost}   onClick={handleClear}>Clear</button>
        </div>
      </div>

      {results === null ? (
        <p className={styles.hint} style={{ padding: '20px 16px' }}>
          Enter criteria above and press Search.
        </p>
      ) : (
        <TripTable
          trips={results}
          columns={['attraction_name', 'transport_company_name', 'departure_time', 'price', 'available_seats']}
        />
      )}
    </div>
  )
}
