import { React, PropTypes, connect } from 'perun-core'
import ModalLocationWrapper from './ModalLocationWrapper'

class AdminConsoleLocationWrapper extends React.Component {
    constructor(props) {
        super(props)
        this.state = {
            inputId: 'root_CUSTOM_NAME',
            locationModal: undefined
        }
    }

    componentDidMount() {
        this.displayLocationSelectionModal(this.state.inputId)

    }
    displayLocationSelectionModal = () => {
        this.setState({ locationModal: <ModalLocationWrapper formid={this.props.formid} formInstance={this.props.formInstance} locationInputId={this.state.inputId} /> })
    }

    render() {
        return <>
            {this.props.children}
            {this.state.locationModal}
        </>
    }
}

AdminConsoleLocationWrapper.contextTypes = {
    intl: PropTypes.object.isRequired
}

AdminConsoleLocationWrapper.propTypes = {
    session: PropTypes.string,
    formid: PropTypes.string,
    children: PropTypes.node,
    locationObjId: PropTypes.string,
    formInstance: PropTypes.object,
    rootLocation: PropTypes.object
}

const mapStateToProps = state => ({
    session: state.security.svSession,
    locationObjId: state.additionalDependentDropdownData.additionalData,
    rootLocation: state.rootLocation.location,

})

export default connect(mapStateToProps)(AdminConsoleLocationWrapper)
