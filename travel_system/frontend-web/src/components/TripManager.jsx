import React, { useState, useEffect } from 'react'
import { TripService } from '../service/tripService'
import styles from './Panel.module.css'
import formStyles from './Form.module.css'

const EMPTY_FORM = {
  attraction_name: '',
  transport_company_name: '',
  departure_time: '',
  price: '',
  available_seats: ''
}

export default function TripManager({ onChanged, selectedTrip }) {
  const [form,   setForm]   = useState(EMPTY_FORM)
  const [editId, setEditId] = useState(null)
  const [notice, setNotice] = useState(null)

  useEffect(() => {
    if (selectedTrip) {
      setEditId(selectedTrip.id)
      setForm({
        attraction_name:        selectedTrip.attraction_name,
        transport_company_name: selectedTrip.transport_company_name,
        departure_time:         selectedTrip.departure_time,
        price:                  selectedTrip.price,
        available_seats:        selectedTrip.available_seats
      })
      setNotice(null)
    } else {
      setEditId(null)
      setForm(EMPTY_FORM)
    }
  }, [selectedTrip])

  function handleChange(e) {
    setForm(prev => ({ ...prev, [e.target.name]: e.target.value }))
  }

  async function handleSave() {
    setNotice(null)
    try {
      const data = {
        attraction_name:        form.attraction_name,
        transport_company_name: form.transport_company_name,
        departure_time:         form.departure_time,
        price:                  parseFloat(form.price),
        available_seats:        parseInt(form.available_seats)
      }
      if (editId) {
        await TripService.updateTrip(editId, data)
        setNotice({ type: 'success', msg: 'Trip updated!' })
      } else {
        await TripService.createTrip(data)
        setNotice({ type: 'success', msg: 'Trip created!' })
      }
      setForm(EMPTY_FORM)
      setEditId(null)
      await onChanged()
    } catch (err) {
      setNotice({ type: 'error', msg: err.message })
    }
  }

  async function handleDelete() {
    if (!editId) {
      setNotice({ type: 'error', msg: 'Select a trip from the table first.' })
      return
    }
    setNotice(null)
    try {
      await TripService.deleteTrip(editId)
      setNotice({ type: 'success', msg: 'Trip deleted.' })
      setForm(EMPTY_FORM)
      setEditId(null)
      await onChanged()
    } catch (err) {
      setNotice({ type: 'error', msg: err.message })
    }
  }

  function handleClear() {
    setForm(EMPTY_FORM)
    setEditId(null)
    setNotice(null)
  }

  return (
    <div className={styles.panel} style={{ gridColumn: '1 / -1' }}>
      <div className={styles.header}>
        <span className={styles.title}>
          Manage Trips
          {editId && <span className={styles.count}>Editing ID {editId}</span>}
        </span>
        <span className={styles.hint}>
          {editId
            ? 'Editing selected trip — change fields and click Update, or click Delete'
            : 'Click a trip in the table above to edit/delete, or fill in to create new'}
        </span>
      </div>

      <div className={formStyles.form} style={{ flexWrap: 'wrap' }}>
        <div className={formStyles.field} style={{ flex: '1 1 150px' }}>
          <label>Attraction</label>
          <input
            name="attraction_name"
            value={form.attraction_name}
            onChange={handleChange}
            placeholder="Peles Castle"
          />
        </div>
        <div className={formStyles.field} style={{ flex: '1 1 130px' }}>
          <label>Company</label>
          <input
            name="transport_company_name"
            value={form.transport_company_name}
            onChange={handleChange}
            placeholder="SunTours"
          />
        </div>
        <div className={formStyles.field} style={{ flex: '0 0 100px' }}>
          <label>Departure</label>
          <input
            name="departure_time"
            value={form.departure_time}
            onChange={handleChange}
            placeholder="08:00"
          />
        </div>
        <div className={formStyles.field} style={{ flex: '0 0 80px' }}>
          <label>Price</label>
          <input
            name="price"
            type="number"
            value={form.price}
            onChange={handleChange}
            placeholder="120"
          />
        </div>
        <div className={formStyles.field} style={{ flex: '0 0 80px' }}>
          <label>Seats</label>
          <input
            name="available_seats"
            type="number"
            value={form.available_seats}
            onChange={handleChange}
            placeholder="10"
          />
        </div>
        <div className={formStyles.actions}>
          <button className={formStyles.btnPrimary} onClick={handleSave}>
            {editId ? 'Update' : 'Create'}
          </button>
          <button
            className={formStyles.btnGhost}
            onClick={handleDelete}
            style={{ color: '#e05555' }}
          >
            Delete
          </button>
          <button className={formStyles.btnGhost} onClick={handleClear}>
            Clear
          </button>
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
