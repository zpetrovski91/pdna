import { React, ReactDOM, PropTypes, ComponentManager, redux, connect, axios, elements } from 'perun-core'
const { useEffect } = React
const { store } = redux
import { ui, core } from './Spatial'
const { factory, Map } = core
import { formatCurrency } from '../Claim/Calculation/utils'
import { isValidArray } from '../../helpers/utils'
import { getMainLabel } from '../../helpers/labels'
import { id, center, zoomLevel, layerList } from './config'
import { jsonToURI } from '../../helpers/utils'
const { alertUser } = elements

const goToEarthMap = (coordinatePair, locationName) => {
  const lat = Number(coordinatePair[0])
  const lng = Number(coordinatePair[1])
  // const geojson = {
  // type: 'Feature',
  // properties: {
  // name: locationName ? encodeURIComponent(locationName) : ''
  // },
  // geometry: {
  // type: 'Point',
  // coordinates: [lng, lat]
  // }
  // }
  const geojson = {
    type: 'Point',
    coordinates: [lng, lat]
  }
  const url = `https://earthmap.org/compare.html?geoJson=${JSON.stringify(geojson)}&zoom=13&hidePanel=true`
  // const url = `https://earthmap.org/?polygon=${JSON.stringify(geojson)}&aoi=am&zoom=6&embed=true`
  window.open(url, '_blank')
}

const disasterCallback = (disasterObjId, session, fakeargs, context) => {
  Map.closePopup()
  let coordinatePair = [{}]
  let cords = []
  let url = `${window.server}/WsPdna/getChildCoordinates/${session}/${disasterObjId}`
  axios.get(url).then(res => {
    if (res.data.data.length > 0) {
      res.data.data.map((el, i) => {
        let objIdLocation = Object.keys(el)
        Object.values(el).map((cord) => {
          coordinatePair.unshift(cord['LONGITUDE'])
          coordinatePair.unshift(cord['LATITUDE'])
        })
        generateAdditionalInfo(coordinatePair, fakeargs, disasterObjId, objIdLocation[0], session)
        cords.push(coordinatePair)
        coordinatePair = [{}]
        if (res.data.data.length === i + 1) {
          fitterfunc(cords)
        }
      })

    } else {
      alertUser(true, 'info', `${getMainLabel('disaster_no_child', context)}`)
    }
  }).catch(err => {
    console.error(err)
    const title = err.response?.data?.title || err
    const msg = err.response?.data?.message || ''
    alertUser(true, "error", title, msg);
  });
}

const fitterfunc = (arrOfCords) => {
  let cords = arrOfCords.map(subArr => subArr.filter(item => typeof item !== 'object' || Object.keys(item).length > 0))
  Map.fitBounds(cords);
}

const generateAdditionalInfo = (coordinatePair, fakeargs, disasterObjId, objIdLocation, session) => {
  const markers = factory.featureGroup().addTo(Map)
  const markerConfig = { icon: factory.divIcon({ className: 'marker-icon sub-disaster-style' }) }
  const marker = factory.marker(coordinatePair, markerConfig)
  markers.addLayer(marker)
  const { locale, currency, context } = fakeargs
  const args = { marker, markers, coordinatePair, locale, currency, context }
  zoomToMarker(args, disasterObjId, session, true, objIdLocation)
}

const zoomToMarker = (args, disasterObjId, session, callback, objectIdLocation) => {
  const { marker, markers, locale, currency, context, coordinatePair, renderedFromAdminConsole } = args
  const markerLatLngs = [marker.getLatLng()]
  const markerBounds = factory.latLngBounds(markerLatLngs)
  const popup = factory.popup()
  marker.on('popupopen', () => {
    if (callback) {
      let url = window.server + `/WsPdna/getCoordinates/${session}`
      const dataObj = { TABLE_NAME: 'LOCATION', OBJECT_ID: disasterObjId, LOCATION_OBJ_ID: parseInt(objectIdLocation) }
      const data = jsonToURI(dataObj)
      axios({
        method: "post",
        data,
        url: url,
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
      }).then(res => {
        coordinatePair[2] = {
          totalClaims: res.data.data[0][`${objectIdLocation}`]?.TOTAL_CLAIMS,
          totalDamage: res.data.data[0][`${objectIdLocation}`]?.TOTAL_DAMAGE,
          totalLoss: res.data.data[0][`${objectIdLocation}`]?.TOTAL_LOSS,
          locationName: res.data.data[0][`${objectIdLocation}`]?.LOCATION
        }
        const coordinatePairCopy = coordinatePair.slice(0, 2)
        const container = factory.DomUtil.create('div')
        ReactDOM.render(
          <React.Fragment>
            <p className='mb-0'>{getMainLabel('location', context)}&#58;{' '}<strong>{coordinatePair[2]?.locationName}</strong></p>
            <p className='mt-1 mb-0'>{getMainLabel('coordinates', context)}&#58;{' '}<strong>{coordinatePairCopy.toString()}</strong></p>
            <p className='mt-1 mb-0'>{getMainLabel('total_claims', context)}&#58;{' '}<strong>{coordinatePair[2]?.totalClaims}</strong></p>
            <p className='mt-1 mb-0'>{getMainLabel('total_damage', context)}&#58;{' '}<strong>{formatCurrency(locale, currency, coordinatePair[2]?.totalDamage || '0')}</strong></p>
            <p className='mt-1'>{getMainLabel('total_loss', context)}&#58;{' '}<strong>{formatCurrency(locale, currency, coordinatePair[2]?.totalLoss || '0')}</strong></p>
            <div className='map-details-btn-container'>
              <button className='show-details-btn' onClick={() => goToEarthMap(coordinatePairCopy, coordinatePair[2]?.locationName)}>
                {getMainLabel('open_earth_map', context)}
              </button>
            </div>
          </React.Fragment>,
          container
        );
        popup.setContent(container)
      }).catch(err => {
        console.error(err)
        const title = err.response?.data?.title || err
        const msg = err.response?.data?.message || ''
        alertUser(true, "error", title, msg);
      });
    }
  });
  const coordinatePairCopy = coordinatePair.slice(0, 2)
  const container = factory.DomUtil.create('div')
  ReactDOM.render(
    <React.Fragment>
      <p className='mb-0'>{getMainLabel('location', context)}&#58;{' '}<strong>{coordinatePair[2]?.locationName}</strong></p>
      <p className='mt-1 mb-0'>{getMainLabel('coordinates', context)}&#58;{' '}<strong>{coordinatePairCopy.toString()}</strong></p>
      {!renderedFromAdminConsole && (
        <>
          <p className='mt-1 mb-0'>{getMainLabel('total_claims', context)}&#58;{' '}<strong>{coordinatePair[2]?.totalClaims}</strong></p>
          <p className='mt-1 mb-0'>{getMainLabel('total_damage', context)}&#58;{' '}<strong>{formatCurrency(locale, currency, coordinatePair[2]?.totalDamage || '0')}</strong></p>
          <p className='mt-1'>{getMainLabel('total_loss', context)}&#58;{' '}<strong>{formatCurrency(locale, currency, coordinatePair[2]?.totalLoss || '0')}</strong></p>
        </>
      )}
      <div className='map-details-btn-container'>
        {disasterObjId && !callback && <button className='show-details-btn' onClick={() => disasterCallback(disasterObjId, session, args, context)}>{getMainLabel('show_details', context)}</button>}
        <button className='show-details-btn' onClick={() => goToEarthMap(coordinatePairCopy, coordinatePair[2]?.locationName)}>{getMainLabel('open_earth_map', context)}</button>
      </div>
    </React.Fragment>,
    container
  )
  popup.setContent(container)
  marker.bindPopup(popup).addTo(Map)
  if (markers && markers._layers) {
    if (Object.keys(markers._layers).length > 1) {
      Map.fitBounds(markers.getBounds())
    } else {
      Map.fitBounds(markerBounds)
    }
  }
}

const onClick = (latLng, consoleLocationFormInstance, consoleLocationFormId, markers) => {

  const lat = Number(latLng.lat.toFixed(4))
  const lng = Number(latLng.lng.toFixed(4))
  const formData = ComponentManager.getStateForComponent(consoleLocationFormId, 'formTableData')
  if (formData) {
    formData.LATITUDE = Number(lat)
    formData.LONGITUDE = Number(lng)
  }
  markers.clearLayers();
  const markerConfig = { icon: factory.divIcon({ className: 'marker-icon' }) }
  const marker = factory.marker(latLng, markerConfig)
  markers.addLayer(marker)
  ComponentManager.setStateForComponent(consoleLocationFormId, 'formTableData', formData)
  consoleLocationFormInstance.setState({ formTableData: formData })
}

const MapContainer = (props, context) => {
  const {
    locale, currency, coordinates, disasterClaimCoordinates, additionalData,
    consoleLocationManagement, consoleLocationFormInstance, consoleLocationFormId, renderedFromAdminConsole
  } = props
  const markers = factory.featureGroup().addTo(Map)

  useEffect(() => {
    if (!props.disasterObjId) {
      Map.setView(center, zoomLevel)
    }
    return () => {
      markers.clearLayers()
      Map.removeLayer(markers)
      Map.eachLayer(function (layer) {
        if (layer.toGeoJSON) {
          Map.removeLayer(layer);
        }
      });
    }
  }, [])

  useEffect(() => {
    if (coordinates) {
      const markerConfig = { icon: factory.divIcon({ className: 'marker-icon' }) }
      const marker = factory.marker(coordinates, markerConfig)
      markers.addLayer(marker)
      const args = { marker, markers, coordinatePair: coordinates, context, renderedFromAdminConsole }
      zoomToMarker(args, props.disasterObjId, props.svSession)
    }

    return () => {
      markers.clearLayers()
    }
  }, [coordinates, markers, context])

  useEffect(() => {
    if (disasterClaimCoordinates && isValidArray(disasterClaimCoordinates, 1)) {
      disasterClaimCoordinates.forEach(coordinatePair => {
        const markerConfig = { icon: factory.divIcon({ className: 'marker-icon' }) }
        const marker = factory.marker(coordinatePair, markerConfig)
        markers.addLayer(marker)
        const args = { marker, markers, coordinatePair, additionalData, locale, currency, context, renderedFromAdminConsole }
        zoomToMarker(args, props.disasterObjId, props.svSession)
      })
    }

    return () => {
      markers.clearLayers()
    }
  }, [disasterClaimCoordinates, additionalData, locale, currency, markers, context])

  useEffect(() => {
    if (consoleLocationManagement) {
      Map.on('click', (e) => onClick(e.latlng, consoleLocationFormInstance, consoleLocationFormId, markers))
    }

    return () => {
      Map.off('click');
    };
  }, [consoleLocationManagement, consoleLocationFormInstance, consoleLocationFormId])

  return ui.init(store.getState().security.svSession)
    .addRasterLayers(layerList[0], layerList[1], { collapsed: true })
    .addFullScreenControl()
    .render(id, true)
}

MapContainer.contextTypes = {
  intl: PropTypes.object.isRequired
}

MapContainer.propTypes = {
  locale: PropTypes.string,
  currency: PropTypes.string,
  coordinates: PropTypes.array,
  disasterClaimCoordinates: PropTypes.array,
  consoleLocationManagement: PropTypes.bool,
  consoleLocationFormInstance: PropTypes.object,
  consoleLocationFormId: PropTypes.string,
}

const mapStateToProps = state => ({
  locale: state.intl.locale,
  currency: state.currency.currentCurrency,
  coordinates: state.coordinates.coordinates,
  disasterClaimCoordinates: state.coordinates.disasterClaimCoordinates?.coordinates,
  consoleLocationManagement: state.consoleLocationManagement.consoleLocationManagement,
  consoleLocationFormInstance: state.consoleLocationManagement.formInstance,
  consoleLocationFormId: state.consoleLocationManagement.formId,
  svSession: state.security.svSession,
})

export default connect(mapStateToProps)(MapContainer)