import {
    React, PropTypes, ComponentManager, GridManager, axios, connect, elements, ExportableGrid, Loading
} from 'perun-core'
const { alertUser } = elements
const { useState, useEffect } = React
import { getMainLabel } from '../../../helpers/labels'
import { selectedRowStyle } from '../../../config/config'
import { strcmp } from '../../../helpers/utils'
import { handleErrorResponse } from '../../../helpers/handleErrorResponse'
import AssignOrgUnit from './AssignOrgUnit'
const Groups = (props, context) => {
    const [loading, setLoading] = useState(false)
    useEffect(() => {
        return () => {
            ComponentManager.cleanComponentReducerState('SVAROG_ORG_UNITS_PER_USER_GRID')
        }
    }, [])
    const onOrgUnitRowClick = (_id, _idx, row) => {
        detachOrgUnit(row['SVAROG_ORG_UNITS.CODE'])
    }

    const detachOrgUnit = (selectedOrgUnit) => {
        alertUser(true, 'warning', getMainLabel('unassign_org_unit_prompt', context), null,
            () => {
                setLoading(true)
                const data = { objectArray: [props.clickedUserRow] }
                const url = `${window.server}/WsPdna/detachUserToOrgUnit/${props.svSession}/${selectedOrgUnit}`
                const reqConfig = { method: 'post', url, data: JSON.stringify(data), headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }
                axios(reqConfig).then(res => {
                    setLoading(false)
                    if (res.data) {
                        const resType = res.data.type?.toLowerCase() || 'info'
                        alertUser(true, resType, res.data.title || '', res.data.message || '')
                        if (strcmp(resType, 'success')) {
                            const gridId = 'SVAROG_ORG_UNITS_PER_USER_GRID'
                            GridManager.reloadGridData(gridId)
                            ComponentManager.setStateForComponent(gridId, null, { rowClicked: undefined })
                        }
                    }
                }).catch(err => {
                    setLoading(false)
                    const { response } = err
                    handleErrorResponse(response, context)
                })
            },
            () => { },
            true, getMainLabel('yes', context), getMainLabel('no', context)
        )
    }


    return (
        <>
            {loading && <Loading />}
            <div className='org-unit-per-user-container'>
                <AssignOrgUnit clickedUserRow={props.clickedUserRow} gridId={'SVAROG_ORG_UNITS_PER_USER_GRID'} />
                <ExportableGrid gridType='READ_URL'
                    className='org-units-grid'
                    key={'SVAROG_ORG_UNITS_PER_USER_GRID'}
                    id={'SVAROG_ORG_UNITS_PER_USER_GRID'}
                    configTableName={`/WsPdna/getTableFieldListCustom/${props.svSession}/SVAROG_ORG_UNITS/0`}
                    dataTableName={`/WsPdna/getAllOrgUnitsPerUser/${props.svSession}/${props.clickedUser}`}
                    onRowClickFunct={onOrgUnitRowClick}
                    minHeight={500}
                    floatDownloadBtnsToRight
                    customSelectedRowStyle={selectedRowStyle}
                    customToolbarDescription={getMainLabel('org_linked_org_units', context)}
                />
            </div>
        </>
    )
}

Groups.contextTypes = {
    intl: PropTypes.object.isRequired
}

const mapStateToProps = state => ({
    svSession: state.security.svSession,
})

export default connect(mapStateToProps)(Groups)