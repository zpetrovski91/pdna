import { React, connect, ComponentManager, PropTypes } from 'perun-core'
const { useEffect } = React

const CldWrapper = (props) => {
    useEffect(() => {
        const isReplant = document.getElementById('root_DISASTER_EFFECTS_IS_REPLANT_POSSIBLE')
        const replacementCost = document.getElementById('root_PRICES_AND_COSTS_REPLACEMENT_COST')
        if (isReplant && !isReplant.checked) {
            if (replacementCost) {
                replacementCost.style.display = 'none'
                document.querySelectorAll('[for="root_PRICES_AND_COSTS_REPLACEMENT_COST"]')[0].style.display = 'none'
            }
        }
        changeReplantPossibleField()
        checkFisheryFields()
        changeFisheryFields()
    }, [])

    const onDisasterEffectsDaysReducedCaptureChange = (e) => {
        const formData = ComponentManager.getStateForComponent(props.formid, 'formTableData')
        const disasterEffectsYieldReductionInput = document.getElementById('root_DISASTER_EFFECTS_YIELD_REDUCTION')
        const disasterEffectsYieldReductionLabel = document.querySelectorAll('[for="root_DISASTER_EFFECTS_YIELD_REDUCTION"]')[0]
        if (e.target.value === '0' || e.target.value === '') {
            if (disasterEffectsYieldReductionInput) {
                disasterEffectsYieldReductionInput.style.display = 'none'
                disasterEffectsYieldReductionLabel.style.display = 'none'
                formData['DISASTER_EFFECTS']['YIELD_REDUCTION'] = undefined
                ComponentManager.setStateForComponent(props.formid, 'formTableData', formData)
                props.formInstance.setState({ formTableData: formData })
            }
        } else {
            if (disasterEffectsYieldReductionInput) {
                disasterEffectsYieldReductionInput.style.display = 'block'
                disasterEffectsYieldReductionLabel.style.display = 'flex'
                ComponentManager.setStateForComponent(props.formid, 'formTableData', formData)
                props.formInstance.setState({ formTableData: formData })
            }
        }
    }

    const onDisasterEffectsTimeUnitsFutureChange = (e) => {
        const formData = ComponentManager.getStateForComponent(props.formid, 'formTableData')
        const disasterEffectsFutureReductAvgInput = document.getElementById('root_DISASTER_EFFECTS_FUTURE_REDUCT_AVG')
        const disasterEffectsFutureReductAvgLabel = document.querySelectorAll('[for="root_DISASTER_EFFECTS_FUTURE_REDUCT_AVG"]')[0]
        if (e.target.value === '0' || e.target.value === '') {
            if (disasterEffectsFutureReductAvgInput) {
                disasterEffectsFutureReductAvgInput.style.display = 'none'
                disasterEffectsFutureReductAvgLabel.style.display = 'none'
                formData['DISASTER_EFFECTS']['FUTURE_REDUCT_AVG'] = undefined
                ComponentManager.setStateForComponent(props.formid, 'formTableData', formData)
                props.formInstance.setState({ formTableData: formData })
            }
        } else {
            if (disasterEffectsFutureReductAvgInput) {
                disasterEffectsFutureReductAvgInput.style.display = 'block'
                disasterEffectsFutureReductAvgLabel.style.display = 'flex'
                ComponentManager.setStateForComponent(props.formid, 'formTableData', formData)
                props.formInstance.setState({ formTableData: formData })
            }
        }
    }

    const changeFisheryFields = () => {
        const disasterEffectsDaysReducedCaptureInput = document.getElementById('root_DISASTER_EFFECTS_DAYS_REDUCED_CAPTURE')
        const disasterEffectsTimeUnitsFutureInput = document.getElementById('root_DISASTER_EFFECTS_TIME_UNITS_FUTURE')
        if (disasterEffectsDaysReducedCaptureInput) {
            disasterEffectsDaysReducedCaptureInput.onchange = onDisasterEffectsDaysReducedCaptureChange
        }
        if (disasterEffectsTimeUnitsFutureInput) {
            disasterEffectsTimeUnitsFutureInput.onchange = onDisasterEffectsTimeUnitsFutureChange
        }
    }

    const checkFisheryFields = () => {
        const formData = ComponentManager.getStateForComponent(props.formid, 'formTableData')
        if (formData['DISASTER_EFFECTS']) {
            const yieldReduction = formData['DISASTER_EFFECTS']['YIELD_REDUCTION']
            const futureReductAvg = formData['DISASTER_EFFECTS']['FUTURE_REDUCT_AVG']
            if (!yieldReduction) {
                const disasterEffectsYieldReductionInput = document.getElementById('root_DISASTER_EFFECTS_YIELD_REDUCTION')
                const disasterEffectsYieldReductionLabel = document.querySelectorAll('[for="root_DISASTER_EFFECTS_YIELD_REDUCTION"]')[0]
                if (disasterEffectsYieldReductionInput && disasterEffectsYieldReductionLabel) {
                    disasterEffectsYieldReductionInput.style.display = 'none'
                    disasterEffectsYieldReductionLabel.style.display = 'none'
                }
            }
            if (!futureReductAvg) {
                const disasterEffectsFutureReductAvgInput = document.getElementById('root_DISASTER_EFFECTS_FUTURE_REDUCT_AVG')
                const disasterEffectsFutureReductAvgLabel = document.querySelectorAll('[for="root_DISASTER_EFFECTS_FUTURE_REDUCT_AVG"]')[0]
                if (disasterEffectsFutureReductAvgInput && disasterEffectsFutureReductAvgLabel) {
                    disasterEffectsFutureReductAvgInput.style.display = 'none'
                    disasterEffectsFutureReductAvgLabel.style.display = 'none'
                }
            }
        }
    }

    const changeReplantPossibleField = () => {
        const isReplant = document.getElementById('root_DISASTER_EFFECTS_IS_REPLANT_POSSIBLE')
        if (isReplant) {
            isReplant.onchange = customOnChange
        }
    }

    const customOnChange = (e) => {
        const replacementCost = document.getElementById('root_PRICES_AND_COSTS_REPLACEMENT_COST')
        const returnRevenue = document.getElementById('root_PRICES_AND_COSTS_RETURN_REVENUE')
        const formData = ComponentManager.getStateForComponent(props.formid, 'formTableData')
        formData['DISASTER_EFFECTS']['IS_REPLANT_POSSIBLE'] = e.target.checked

        if (!e.target.checked) {
            if (replacementCost && returnRevenue) {
                replacementCost.style.display = 'none'
                returnRevenue.style.display = 'none'
                document.querySelectorAll('[for="root_PRICES_AND_COSTS_REPLACEMENT_COST"]')[0].style.display = 'none'
                document.querySelectorAll('[for="root_PRICES_AND_COSTS_RETURN_REVENUE"]')[0].style.display = 'none'
                if (!formData['PRICES_AND_COSTS']) {
                    formData['PRICES_AND_COSTS'] = {}
                }
                formData['PRICES_AND_COSTS']['REPLACEMENT_COST'] = undefined
                formData['PRICES_AND_COSTS']['RETURN_REVENUE'] = undefined
                ComponentManager.setStateForComponent(props.formid, 'formTableData', formData)
                props.formInstance.setState({ formTableData: formData })
            }
        } else {
            if (replacementCost && returnRevenue) {
                replacementCost.style.display = 'block'
                returnRevenue.style.display = 'block'
                document.querySelectorAll('[for="root_PRICES_AND_COSTS_REPLACEMENT_COST"]')[0].style.display = 'block'
                document.querySelectorAll('[for="root_PRICES_AND_COSTS_RETURN_REVENUE"]')[0].style.display = 'block'
                ComponentManager.setStateForComponent(props.formid, 'formTableData', formData)
                props.formInstance.setState({ formTableData: formData })
            }
        }
    }

    const generateOutsideBtn = () => {
        let addCustomOutsideButtonFunction
        let addCustomOutsideButtonName
        if (ComponentManager.getStateForComponent(props.formid)) {
            addCustomOutsideButtonFunction = ComponentManager.getStateForComponent(props.formid, 'addCustomOutsideButtonFunction')
            addCustomOutsideButtonName = ComponentManager.getStateForComponent(props.formid, 'addCustomOutsideButtonName')
            if (addCustomOutsideButtonFunction && addCustomOutsideButtonName) {
                return (
                    <>
                        <button type='button' onClick={addCustomOutsideButtonFunction}>
                            {addCustomOutsideButtonName}
                        </button>
                    </>
                )
            }
        } else return <></>

    }

    return (
        <>
            {props.children}
            {generateOutsideBtn()}
        </>
    )
}

const mapStateToProps = (state) => ({
    svSession: state.security.svSession,
})

CldWrapper.contextTypes = {
    intl: PropTypes.object.isRequired,
}

export default connect(mapStateToProps)(CldWrapper)
