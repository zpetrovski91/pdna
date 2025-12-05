import { React, PropTypes, ComponentManager, ExportableGrid, connect, elements, axios, GridManager } from 'perun-core'
const { useEffect, useReducer, } = React
const { alertUser } = elements
import useMount from '../../helpers/hooks/useMount'
import CONSTANTS from '../../helpers/constants/constants'
const { SVAROG_USER_GROUPS, SVAROG_USERS, USER_GROUP } = CONSTANTS
import { selectedRowStyle } from '../../config/config'
import { getMainLabel } from '../../helpers/labels'
import { handleErrorResponse } from '../../helpers/handleErrorResponse'
const UserGroups = ({ session }, context) => {
  const initialState = { userGroupsGrid: undefined, usersPerGroupGrid: undefined, usersPerGroupGridId: '' }
  const reducer = (currState, update) => ({ ...currState, ...update })
  const [state, setState] = useReducer(reducer, initialState)
  const { userGroupsGrid, usersPerGroupGrid, usersPerGroupGridId } = state

  useMount(() => generateGrid())

  useEffect(() => {
    return () => ComponentManager.cleanComponentReducerState(usersPerGroupGridId)
  }, [usersPerGroupGridId])

  const onUserGroupRowClick = (id, idx, row, ...args) => {

    const objectId = row[`${args[0]}.OBJECT_ID`]
    const usersPerGroupGridId = `${args[1]}_PER_GROUP_GRID_${objectId}`
    const gridConfig = `/ReactElements/getTableFieldList/${session}/${args[1]}`
    const gridData = `/ReactElements/getObjectByLink/${session}/${objectId}/${args[1]}/${args[2]}/1000`
    const usersPerGroupGrid = <ExportableGrid gridType='READ_URL' key={usersPerGroupGridId} id={usersPerGroupGridId}
      configTableName={gridConfig} dataTableName={gridData} minHeight={250} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle} onRowClickFunct={(id, idx, row) => onUserClick(id, idx, row, objectId, usersPerGroupGridId)}
    />

    setState({ usersPerGroupGrid, usersPerGroupGridId })
  }

  const onUserClick = (id, idx, row, objectId, usersPerGroupGridId) => {
    const objectIdUser = row[`SVAROG_USERS.OBJECT_ID`]
    alertUser(true, 'warning', getMainLabel('detach_user_from_user_group', context), null,
      () => handleDetach(objectIdUser, objectId, usersPerGroupGridId), () => { },
      true, getMainLabel('yes', context), getMainLabel('no', context)
    )
  }

  const generateGrid = () => {
    const userGroupsGridId = `${SVAROG_USER_GROUPS}_GRID`
    const gridConfig = `/ReactElements/getTableFieldList/${session}/${SVAROG_USER_GROUPS}`
    const gridData = `/ReactElements/getTableData/${session}/${SVAROG_USER_GROUPS}/0`
    const userGroupsGrid = <ExportableGrid gridType='READ_URL' key={userGroupsGridId} id={userGroupsGridId} configTableName={gridConfig} dataTableName={gridData}
      onRowClickFunct={(id, idx, row) => onUserGroupRowClick(id, idx, row, SVAROG_USER_GROUPS, SVAROG_USERS, USER_GROUP, session)}
      minHeight={250} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
    />
    setState({ userGroupsGrid })
  }
  const handleDetach = (objectIdUser, objectId, usersPerGroupGridId) => {

    const verbPath = `WsPdna/detachUserFromGroup/${session}/${objectIdUser}/${objectId}`;
    const url = `${window.server}/${verbPath}`;
    axios.get(url).then(res => {
      const resType = res.data.type?.toLowerCase() || 'info'
      alertUser(true, resType, res.data.title || '', res.data.message || '')
      GridManager.reloadGridData(usersPerGroupGridId)
    }).catch(err => {
      const { response } = err
      handleErrorResponse(response, context)
    })
  }
  return <div className='data-container-secondary p-3'>
    {userGroupsGrid}
    {usersPerGroupGrid && <div className='mt-4'>
      <h4 className='text-center'>{getMainLabel('users_belonging_to_the_selected_group', context)}</h4>
      {usersPerGroupGrid}
    </div>}
  </div>
}

UserGroups.contextTypes = {
  intl: PropTypes.object.isRequired
}

UserGroups.propTypes = {
  session: PropTypes.string
}

const mapStateToProps = state => ({
  session: state.security.svSession
})

export default connect(mapStateToProps)(UserGroups)
