import { React, ComponentManager, redux, connect, axios, PropTypes, elements } from 'perun-core';
const { alertUser } = elements
const { useEffect, useState } = React;
const { store } = redux;
import { ui, core } from './Spatial';
const { Map, factory } = core;
import { id, center, zoomLevel, layerList } from './config';
import { handleErrorResponse } from '../../helpers/handleErrorResponse';
import { getTableLabel, getMainLabel } from '../../helpers/labels';


const MapContainer = (props, context) => {
    const { formId, claimLocationObjId, session, formInstance, closeModal } = props;
    const [selectedCoordinates, setSelectedCoordinates] = useState({ lat: null, lng: null });
    const markers = factory.featureGroup().addTo(Map);

    useEffect(() => {
        const formData = ComponentManager.getStateForComponent(formId, 'formTableData');
        if (formData && formData.asset_claim_location_info && formData.asset_claim_location_info.LATITUDE) {
            const lat = formData.asset_claim_location_info.LATITUDE;
            const lng = formData.asset_claim_location_info.LONGITUDE;
            setSelectedCoordinates({ lat, lng });
            addMarker({ lat, lng })
            const bounds = factory.latLngBounds([[lat, lng]]);
            Map.fitBounds(bounds);
        }
        else {
            markers.clearLayers();
        }
    }, [formId, formInstance]);

    useEffect(() => {
        const verbPath = `ReactElements/getRowDataByObjectId/${session}/${claimLocationObjId}/LOCATION`;
        const url = `${window.server}/${verbPath}`;
        const formData = ComponentManager.getStateForComponent(formId, 'formTableData');
        if (formData &&
            (!formData.asset_claim_location_info || (!formData.asset_claim_location_info.LATITUDE && !formData.asset_claim_location_info.LONGITUDE))) {
            axios.get(url)
                .then(res => {
                    if (res) {
                        const lat = res.data[0]["LOCATION.LATITUDE"];
                        const lng = res.data[0]["LOCATION.LONGITUDE"];
                        if (lat && lng) {
                            const coordinates = [lat, lng];
                            const bounds = factory.latLngBounds([coordinates]);
                            Map.fitBounds(bounds);
                        } else {
                            Map.setView(center, zoomLevel);
                        }
                    }
                })
                .catch(err => {
                    const { response } = err;
                    handleErrorResponse(response, context);
                });
        }

    }, [markers, formInstance, selectedCoordinates]);

    const addMarker = (latLng) => {
        markers.clearLayers();
        const markerConfig = { icon: factory.divIcon({ className: 'marker-icon' }) };
        const marker = factory.marker(latLng, markerConfig);
        markers.addLayer(marker);
    };

    const handleMapClick = (e) => {
        const lat = Number(e.latlng.lat.toFixed(4));
        const lng = Number(e.latlng.lng.toFixed(4));

        const formData = ComponentManager.getStateForComponent(formId, 'formTableData');
        if (!formData.asset_claim_location_info) {
            formData.asset_claim_location_info = {};
        }

        formData.asset_claim_location_info.LATITUDE = lat;
        formData.asset_claim_location_info.LONGITUDE = lng;
        if (formData.LOCATION) {
            formData.asset_claim_location_info.LOCATION = formData.LOCATION
        } else {
            if (!formData.asset_claim_location_info.LOCATION) {
                formData.asset_claim_location_info.LOCATION = ''
            }
        }

        ComponentManager.setStateForComponent(formId, 'formTableData', formData);
        formInstance.setState({ formTableData: formData });
        formInstance.onInputChange(formData);
        setSelectedCoordinates({ lat, lng });
        addMarker({ lat, lng });

        alertUser(
            true,
            'warning',
            getTableLabel('asset_claim', 'selected_coordinates', context) + " " + lat + " , " + lng + '?',
            null,
            () => {
                closeModal();
            },
            () => {
                formData.asset_claim_location_info.LATITUDE = undefined;
                formData.asset_claim_location_info.LONGITUDE = undefined;
                ComponentManager.setStateForComponent(formId, 'formTableData', formData);
                formInstance.setState({ formTableData: formData });
                formInstance.onInputChange(formData);
                setSelectedCoordinates({ lat: null, lng: null })
                markers.clearLayers();
            },
            true,
            getMainLabel('yes', context),
            getMainLabel('no', context)
        );
    };


    useEffect(() => {
        Map.on('click', handleMapClick);
        return () => {
            Map.off('click', handleMapClick);
            markers.clearLayers();
        };
    }, []);

    return (
        <div>
            {ui.init(store.getState().security.svSession)
                .addRasterLayers(layerList[0], layerList[1], { collapsed: true })
                .addFullScreenControl()
                .render(id, true)}
            <div className="coordinates-display">
                {selectedCoordinates.lat !== null && selectedCoordinates.lng !== null ? (
                    <p>{getTableLabel('asset_claim', 'latitude_asset_claim', context)} {selectedCoordinates.lat}, {getTableLabel('asset_claim', 'longitude_asset_claim', context)} {selectedCoordinates.lng}</p>
                ) : (
                    <p>{getTableLabel('asset_claim', 'no_coordinates_asset_claim', context)}</p>
                )}
            </div>
        </div>
    );
};

MapContainer.contextTypes = {
    intl: PropTypes.object.isRequired
};

const mapStateToProps = state => ({
    claimLocationObjId: state.selectedClaim.locationObjId,
    session: state.security.svSession,
});

export default connect(mapStateToProps)(MapContainer);