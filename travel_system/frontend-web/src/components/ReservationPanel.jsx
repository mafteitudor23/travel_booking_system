import React, { useState } from 'react'
import { TripService } from '../service/tripService'
import styles from './Panel.module.css'
import formStyles from './Form.module.css'

export default function ReservationPanel({ selectedTrip, onBooked }) {
  const [name,    setName]    = useState('')
  const [phone,   setPhone]   = useState('')
  const [tickets, setTickets] = useState(1)
  const [notice,  setNotice]  = useState(null)

  async function handleBook() {
    setNotice(null)
    if (!selectedTrip) {
      setNotice({ type: 'error', msg: 'Please select a trip from the list above first.' })
      return
    }
    try {
      await TripService.bookTickets(selectedTrip.id, name, phone, Number(tickets))
      setNotice({ type: 'success', msg: `✓ Booked ${tickets} ticket(s) for ${name}. Reservation confirmed!` })
      setName('')
      setPhone('')
      setTickets(1)
      await onBooked()
    } catch (err) {
      setNotice({ type: 'error', msg: err.message })
    }
  }

  function handleReset() {
    setName('')
    setPhone('')
    setTickets(1)
    setNotice(null)
  }

  return (
    <div className={styles.panel}>
      <div className={styles.header}>
        <span className={styles.title}>Make a Reservation</span>
      </div>

      <div className={`${styles.selectedTrip} ${!selectedTrip ? styles.selectedTripEmpty : ''}`}>
        {selectedTrip
          ? `✓  ${selectedTrip.attraction_name} · ${selectedTrip.transport_company_name} · ${selectedTrip.departure_time} · ${selectedTrip.available_seats} seat(s) left`
          : '← Select a trip from the table above'}
      </div>

      <div className={formStyles.form} style={{ flexWrap: 'wrap' }}>
        <div className={formStyles.field} style={{ flex: '1 1 160px' }}>
          <label>Customer Name</label>
          <input type="text" placeholder="Ion Popescu" value={name} onChange={e => setName(e.target.value)} />
        </div>
        <div className={formStyles.field} style={{ flex: '1 1 140px' }}>
          <label>Phone Number</label>
          <input type="text" placeholder="07xx xxx xxx" value={phone} onChange={e => setPhone(e.target.value)} />
        </div>
        <div className={formStyles.field} style={{ flex: '0 0 100px' }}>
          <label>Tickets</label>
          <input type="number" min="1" max="99" value={tickets} onChange={e => setTickets(e.target.value)} />
        </div>
        <div className={formStyles.actions}>
          <button className={formStyles.btnAccent} onClick={handleBook}>Book Tickets</button>
          <button className={formStyles.btnGhost}  onClick={handleReset}>Reset</button>
        </div>
      </div>

      {notice && (
        <div className={`${styles.notice} ${notice.type === 'success' ? styles.noticeSuccess : styles.noticeError}`}>
          {notice.msg}
        </div>
      )}
    </div>
  )
}
