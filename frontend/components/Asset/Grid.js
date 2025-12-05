import { React, PropTypes, ComponentManager, ExportableGrid, elements, redux, connect, axios, Loading } from 'perun-core'
const { useEffect, useState } = React
const { store } = redux
const { alertUser } = elements
import { selectedRowStyle } from '../../config/config'
import { tableName } from './config'
import { getMainLabel } from '../../helpers/labels'
import { handleRowSelection, strcmp, isValidArray, downloadFile } from '../../helpers/utils'

const Grid = ({ gridType, gridId, data, assetType, session, onAssetRowClick, removeAssetTypes, context, toggleRemove, assetObjId }) => {

  const [loading, setLoading] = useState(false);
  useEffect(() => {

    const removeAssetTypePrompt = () => {
      if (!assetObjId) {
        alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', context))
      } else {
        alertUser(true, 'warning', getMainLabel('remove_asset_types_prompt', context) + '?', null,
          () => {
            removeAssetTypes(assetObjId, assetType, session),
              ComponentManager.setStateForComponent(gridId, null, { rowClicked: undefined })
            store.dispatch({ type: "RESET_THE_ASSET_OBJECT_ID" })
          }, () => { },
          true, getMainLabel('yes', context), getMainLabel('no', context),
        )
      }
    }

    ComponentManager.setStateForComponent(gridId, null, { customButton: removeAssetTypePrompt })
  }, [assetObjId, gridId, assetType, removeAssetTypes, session, context])

  useEffect(() => {
    const cleanup = () => {
      ComponentManager.cleanComponentReducerState(gridId)
    }
    return () => cleanup()
  }, [assetType, gridId])

  const handleRowSelectionFn = (selectedRows, gridId) => handleRowSelection(selectedRows, gridId)

  useEffect(() => {
    const getReportFunction = () => {
      if (assetObjId) {
        setLoading(true)
        let url = `${window.server}/WsPdna/generateIndicatorsReport/${session}/${assetObjId}/dependent_items/PDF`
        let reqConfig = { method: 'get', url, responseType: 'blob' }
        axios(reqConfig).then(res => {
          if (res) {
            downloadFile(res)
          }
          setLoading(false)
        }).catch(err => {
          setLoading(false)
          console.error(err)
          const title = err.response?.data?.title || err
          const msg = err.response?.data?.message || ''
          alertUser(true, 'error', title, msg)
        })

      } else {
        alertUser(true, 'info', getMainLabel('select_at_least_one_grid_row', context))
      }
    }

    ComponentManager.setStateForComponent(gridId, null, { additionalButton: getReportFunction })
  }, [assetObjId, gridId, assetType, removeAssetTypes, session, context])

  const generateGrid = () => {
    const gridConfig = `/WsPdna/getTableFieldList/${session}/${tableName}/${assetType}`
    let gridData = `/ReactElements/getTableWithMultipleFilters/${session}/ASSET_TYPE/SUBSECTOR/AND/${assetType}/100/PKID/DESC`
    if (strcmp(gridType, 'search')) {
      gridData = data
    }
    const type = strcmp(gridType, 'initial') ? 'READ_URL' : 'SEARCH_GRID_DATA'
    const grid = <ExportableGrid gridType={type} key={gridId} id={gridId} configTableName={gridConfig} dataTableName={gridData}
      toggleCustomButton={toggleRemove} customButtonLabel={getMainLabel('remove_asset_type', context)} onRowClickFunct={onAssetRowClick}
      onSelectChangeFunct={handleRowSelectionFn} minHeight={220} floatDownloadBtnsToRight customSelectedRowStyle={selectedRowStyle}
      additionalButtonLabel={getMainLabel('generate_item_report', context)}
    />

    return grid
  }

  return (
    <>
      {loading && <Loading />}
      {generateGrid()}
    </>
  )
}

Grid.propTypes = {
  gridType: PropTypes.string,
  gridId: PropTypes.string,
  data: PropTypes.array,
  assetType: PropTypes.string,
  session: PropTypes.string,
  selectedGridRows: PropTypes.array,
  onAssetRowClick: PropTypes.func,
  removeAssetTypes: PropTypes.func,
  context: PropTypes.object,
  assetObjId: PropTypes.number
}

const mapStateToProps = state => ({
  selectedGridRows: state.selectedGridRows.selectedGridRows,
  assetObjId: state.assetObjId.assetObjId
})

export default connect(mapStateToProps)(Grid)