import { React, PropTypes, redux, connect } from 'perun-core'
const { store } = redux
import { DisasterSearch, EntitySearch, AssetTypeSearch, ClaimSearch } from './Search'

class SearchModal extends React.Component {
  componentDidMount() {
    if (this.props.shouldSearchModalCloseOnEsc) {
      document.addEventListener('keydown', this.closeModalByEscapeKey)
    }
    this.generateModalContent()
    if (this.props.isSecondary) {
      store.dispatch({ type: 'SECONDARY_MODAL_IS_ACTIVE' })
    }
  }

  UNSAFE_componentWillReceiveProps(nextProps) {
    if ((nextProps.shouldSearchModalCloseOnEsc !== this.props.shouldSearchModalCloseOnEsc) && !nextProps.shouldSearchModalCloseOnEsc) {
      document.removeEventListener('keydown', this.closeModalByEscapeKey)
    } else if ((nextProps.shouldSearchModalCloseOnEsc !== this.props.shouldSearchModalCloseOnEsc) && nextProps.shouldSearchModalCloseOnEsc) {
      document.addEventListener('keydown', this.closeModalByEscapeKey)
    }
  }

  componentWillUnmount() {
    if (this.props.shouldSearchModalCloseOnEsc) {
      document.removeEventListener('keydown', this.closeModalByEscapeKey)
    }
    if (this.props.isSecondary) {
      store.dispatch({ type: 'SECONDARY_MODAL_IS_CLOSED' })
    }
  }

  closeModalByEscapeKey = e => {
    if (e.keyCode === 27) {
      this.props.closeModal()
    }
  }

  generateSearchComponent = gridType => {
    const { onRowClick, additionalInfo } = this.props
    let searchComponent
    switch (gridType) {
      case 'DISASTER':
        searchComponent = <DisasterSearch onRowClick={onRowClick} />
        break;
      case 'ENTITY':
        searchComponent = <EntitySearch onRowClick={onRowClick} selectedTargetType={additionalInfo} />
        break;
      case 'ASSET_TYPE':
        searchComponent = <AssetTypeSearch onRowClick={onRowClick} />
        break;
      case 'DISASTER_CLAIM':
        searchComponent = <ClaimSearch onRowClick={onRowClick} />
        break;
      default:
        searchComponent = undefined
        break;
    }

    return searchComponent
  }

  generateModalContent = () => {
    const { gridType } = this.props
    const modalContent = <div id='search-modal-container' className={'search-container-mm'}>
      <div id='search-modal-holder' className='mt-4'>{this.generateSearchComponent(gridType)}</div>
    </div>

    return modalContent
  }

  render() {
    const { modalTitle, closeModal, entitySearchModal } = this.props

    return <div className={`overlay-mm ${entitySearchModal ? 'entity-search-modal' : ''}`}>
      <div className={'container-mm'}>
        <div className={'header-mm'}>
          <h3 className={'title-mm'}>{modalTitle}</h3>
          <span className={`close-cross-mm`} onClick={() => closeModal()}>&#215;</span>
        </div>
        <div className={'content-mm'}>
          {this.generateModalContent()}
        </div>
        <div className={'footer-mm'} />
      </div>
    </div>
  }
}

SearchModal.contextTypes = {
  intl: PropTypes.object.isRequired
}

SearchModal.propTypes = {
  gridType: PropTypes.string,
  additionalInfo: PropTypes.oneOfType([PropTypes.string, PropTypes.number]),
  onRowClick: PropTypes.func,
  closeModal: PropTypes.func,
  modalTitle: PropTypes.string,
  isSecondary: PropTypes.bool,
  shouldSearchModalCloseOnEsc: PropTypes.bool
}

const mapStateToProps = state => ({
  shouldSearchModalCloseOnEsc: state.searchModal.shouldSearchModalCloseOnEsc
})

export default connect(mapStateToProps)(SearchModal)