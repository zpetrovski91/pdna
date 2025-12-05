import { React, redux, connect, ComponentManager, axios, elements, PropTypes } from 'perun-core';
const { useEffect, useState } = React;
const { store } = redux;
const { alertUser } = elements
import { id, center, zoomLevel, layerList, MEASURE_AREA } from './config';
import { ui, core, tools } from './Spatial';
const { Map, factory } = core;
const { draw } = tools;
import area from '@turf/area';
import { getMainLabel, getTableLabel } from '../../helpers/labels'
import { handleErrorResponse } from '../../helpers/handleErrorResponse';

const PolygonMap = (props, context) => {
    const { formId, claimLocationObjId, session, formInstance, type, unitInputType, closeModal } = props;
    const [totalArea, setTotalArea] = useState(0)
    const [unit, setUnit] = useState('')
    useEffect(() => {
        if (claimLocationObjId) {
            const verbPath = `ReactElements/getRowDataByObjectId/${session}/${claimLocationObjId}/LOCATION`;
            const url = `${window.server}/${verbPath}`;
            const formData = ComponentManager.getStateForComponent(formId, 'formTableData');
            if (formData) {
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
            Map.on('new_shape', finishMeasurement);
            draw.polygon.enable(MEASURE_AREA, 4);
            return () => {
                Map.off('new_shape');
                draw.polygon.disable('force');
                Map.eachLayer(function (layer) {
                    if (layer.toGeoJSON) {
                        Map.removeLayer(layer);
                    }
                });
            };
        }
    }, []);

    const calc = (latlngs) => {
        const path = latlngs.map(latlng => [latlng.lat, latlng.lng]);
        const polygon = factory.polygon(path);
        const sqMeters = area(polygon.toGeoJSON());
        const hectares = sqMeters / 10000;

        return {
            area: {
                squareMeters: sqMeters,
                hectares: hectares
            }
        };
    };
    const formatNumber = (num) => {
        return new Intl.NumberFormat(context.intl.locale).format(num);
    };
    const finishMeasurement = (event) => {
        if (event && event.layer) {
            const latlngs = event.layer._latlngs;
            if (latlngs && latlngs.length > 0) {
                const coordinates = latlngs[0].map(coordinate => ({
                    lat: coordinate.lat,
                    lng: coordinate.lng
                }));
                const measurementData = calc(coordinates);
                const formData = ComponentManager.getStateForComponent(formId, 'formTableData');
                const unitType = ComponentManager.getStateForComponent(formId, 'unitType');

                const areaValue = (unitType === '12' || unitInputType === '12')
                    ? Math.round(measurementData.area.hectares)
                    : Math.round(measurementData.area.squareMeters);
                setTotalArea(formatNumber(areaValue));

                if (!formData.damaged_destroyed_units) {
                    formData.damaged_destroyed_units = {}
                }

                ComponentManager.setStateForComponent(formId, 'formTableData', formData);
                const areaUnitLabel = (unitType === '12' || unitInputType === '12')
                    ? getTableLabel('asset_claim', 'hectare', context)
                    : getTableLabel('asset_claim', 'square_metre', context);

                setUnit(areaUnitLabel)
                formInstance.setState({ formTableData: formData }, () => {
                    alertUser(
                        true,
                        'warning',
                        getTableLabel('asset_claim', 'selected_area', context) + " " + formatNumber(areaValue) + " " + areaUnitLabel + '?',
                        null,
                        () => {
                            if (type === 'damaged') {
                                formData.damaged_destroyed_units.DAMAGED_UNITS = areaValue;
                            } else if (type === 'destroyed') {
                                formData.damaged_destroyed_units.DESTROYED_UNITS = areaValue;
                            }
                            ComponentManager.setStateForComponent(formId, 'formTableData', formData);
                            formInstance.setState({ formTableData: formData })
                            closeModal();
                        },
                        () => {
                            Map.eachLayer(function (layer) {
                                if (layer.toGeoJSON) {
                                    Map.removeLayer(layer);
                                }
                            });
                            Map.on('new_shape', finishMeasurement);
                            draw.polygon.enable(MEASURE_AREA, 6);
                            setTotalArea(0)
                        },
                        true,
                        getMainLabel('yes', context),
                        getMainLabel('no', context)
                    );
                });
            }
        }
    };

    return (
        <div>
            {ui.init(store.getState().security.svSession)
                .addRasterLayers(layerList[0], layerList[1], { collapsed: true })
                .addFullScreenControl()
                .render(id, true)}
            <div>
                <p>
                    {getTableLabel('asset_claim', 'total_area', context)} {totalArea} {unit}
                </p>
            </div>
        </div>
    );
};

PolygonMap.contextTypes = {
    intl: PropTypes.object.isRequired
}

const mapStateToProps = (state) => ({
    claimLocationObjId: state.selectedClaim.locationObjId,
    session: state.security.svSession,
});

export default connect(mapStateToProps)(PolygonMap);