import { React, PropTypes, GenericGrid, Modal } from 'perun-core'

export default function LocationGridModal ({ gridId, gridConfig, gridData, onRowClick, modalTitle, closeModal }) {
  const grid = <GenericGrid params='READ_URL' key={gridId} id={gridId}
    configTableName={gridConfig} dataTableName={gridData} onRowClickFunct={onRowClick} minHeight={500}
  />
  return <Modal modalTitle={modalTitle} modalSize={60} modalContent={grid} closeModal={closeModal} />
}

LocationGridModal.propTypes = {
  gridId: PropTypes.string.isRequired,
  gridConfig: PropTypes.string.isRequired,
  gridData: PropTypes.string.isRequired,
  onRowClick: PropTypes.func.isRequired,
  modalTitle: PropTypes.string.isRequired,
  closeModal: PropTypes.func.isRequired
}
