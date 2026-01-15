def factorList = execution.getVariable("factorList");
def govTechResponse = execution.getVariable("govTechResponse");
def requestInfo = execution.getVariable("requestInfo");
def parentProcessDefinitionKey = execution.getVariable("parentProcessDefinitionKey");
def factorTitle = "К сожалению, сейчас мы не можем Вам выдать кредит";
def factorDesc = "Вы не подходите по одному из условий кредитования";
def vars = execution.getVariable("vars");

if (parentProcessDefinitionKey == "payment_grnts_online") {
    factorTitle = vars.FLOW.wiremock.textSFTitle;
    factorDesc = vars.FLOW.wiremock.textSFDesc;
}

if (govTechResponse != null && govTechResponse.data != null) {
    // Iterate through the response data
    for (def item : govTechResponse.data) {
        // Check if taxpayerDataList exists and is not empty
        if (item.taxpayerDataList != null && item.taxpayerDataList.size() > 0) {
            // Iterate through taxpayerDataList
            for (def taxpayerData : item.taxpayerDataList) {
                // Check if actType is not null and not empty
                if (taxpayerData.actType != null && taxpayerData.actType.trim() != "") {
                    def factor = [
                        title   : factorTitle,
                        descr   : factorDesc,
                        code    : taxpayerData.actType,  // Use actType value as code
                        priority: 1,
                        comment : ""
                    ];
                    factorList.add(factor);
                    break;  // Exit after first match (remove if you need all)
                }
            }
            break;  // Exit after first item with taxpayerDataList (remove if you need all)
        }
    }
    execution.setVariable("factorList", factorList);
}
