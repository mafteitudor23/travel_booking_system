import React, { useState, useCallback, useEffect } from 'react'
import { TripService } from './service/tripService'
import AllTripsPanel     from './components/AllTripsPanel'
import SearchPanel       from './components/SearchPanel'
import ReservationPanel  from './components/ReservationPanel'
import ReservationsTable from './components/ReservationsTable'
import TripManager       from './components/TripManager'
import styles            from './App.module.css'

export default function App() {
  const [trips,        setTrips]        = useState([])
  const [reservations, setReservations] = useState([])
  const [selectedTrip, setSelectedTrip] = useState(null)

  const loadData = useCallback(async () => {
    try {
      const [freshTrips, freshReservations] = await Promise.all([
        TripService.getAllTrips(),
        TripService.getReservations()
      ])
      setTrips(freshTrips)
      setReservations(freshReservations)
    } catch (err) {
      console.error('Failed to load data:', err)
    }
  }, [])

  useEffect(() => {
    loadData()

    const ws = new WebSocket('ws://localhost:8080/ws')
    ws.onmessage = (event) => {
      if (event.data === 'TRIPS_UPDATED') {
        loadData()
      }
    }
    ws.onerror = (err) => console.log('WebSocket error:', err)

    return () => ws.close()
  }, [loadData])

  function handleSelectTrip(trip) {
    setSelectedTrip(prev => prev?.id === trip.id ? null : trip)
  }

  const handleBooked = useCallback(async () => {
    await loadData()
    setSelectedTrip(null)
  }, [loadData])

  return (
    <div className={styles.shell}>
      <header className={styles.header}>
        <h1 className={styles.logo}>Travel<em>App</em></h1>
        <div className={styles.userBadge}>
          <span className={styles.dot} />
          Agency: <strong>TudorTravels</strong>
        </div>
      </header>

      <main className={styles.grid}>
        <AllTripsPanel trips={trips} selectedId={selectedTrip?.id} onSelect={handleSelectTrip} />
        <SearchPanel />
        <ReservationPanel selectedTrip={selectedTrip} onBooked={handleBooked} />
        <ReservationsTable reservations={reservations} trips={trips} />
        <TripManager onChanged={loadData} selectedTrip={selectedTrip} />
      </main>
    </div>
  )
}
