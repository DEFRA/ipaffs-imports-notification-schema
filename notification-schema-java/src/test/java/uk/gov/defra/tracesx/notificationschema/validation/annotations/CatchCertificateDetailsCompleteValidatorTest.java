package uk.gov.defra.tracesx.notificationschema.validation.annotations;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.defra.tracesx.notificationschema.representation.CatchCertificateAttachment;
import uk.gov.defra.tracesx.notificationschema.representation.CatchCertificateDetails;
import uk.gov.defra.tracesx.notificationschema.representation.Commodities;
import uk.gov.defra.tracesx.notificationschema.representation.CommodityComplement;
import uk.gov.defra.tracesx.notificationschema.representation.PartOne;
import uk.gov.defra.tracesx.notificationschema.representation.VeterinaryInformation;

class CatchCertificateDetailsCompleteValidatorTest {

  private CatchCertificateDetailsCompleteValidator validator;

  private PartOne partOne;

  @BeforeEach
  void setUp() {
    validator = new CatchCertificateDetailsCompleteValidator();
    partOne = new PartOne();
    withCommodities("03019230");
  }

  @Test
  void shouldReturnTrueIfPartOneIsNull() {
    assertThat(validator.isValid(null, null)).isTrue();
  }

  @Test
  void shouldReturnTrueIfThereAreNoCatchCertificateAttachments() {
    partOne.setVeterinaryInformation(VeterinaryInformation.builder().build());

    assertThat(validator.isValid(partOne, null)).isTrue();
  }

  @Test
  void shouldReturnTrueIfVeterinaryInformationIsNull() {
    assertThat(validator.isValid(partOne, null)).isTrue();
  }

  @Test
  void shouldReturnTrueIfEveryCatchCertificateHasDetails() {
    withAttachments(attachment(2, 2), attachment(1, 1));

    assertThat(validator.isValid(partOne, null)).isTrue();
  }

  @Test
  void shouldReturnFalseIfAnAttachmentHasNoDetails() {
    withAttachments(attachment(1, 0));

    assertThat(validator.isValid(partOne, null)).isFalse();
  }

  @Test
  void shouldReturnFalseIfAnAttachmentHasNullDetails() {
    withAttachments(CatchCertificateAttachment.builder().numberOfCatchCertificates(1).build());

    assertThat(validator.isValid(partOne, null)).isFalse();
  }

  @Test
  void shouldReturnFalseIfAnAttachmentHasFewerDetailsThanCatchCertificates() {
    withAttachments(attachment(1, 1), attachment(3, 2));

    assertThat(validator.isValid(partOne, null)).isFalse();
  }

  @Test
  void shouldReturnFalseIfAnAttachmentHasNoNumberOfCatchCertificatesAndNoDetails() {
    withAttachments(CatchCertificateAttachment.builder().build());

    assertThat(validator.isValid(partOne, null)).isFalse();
  }

  @Test
  void shouldReturnTrueIfCatchCertificateIsNotRequired() {
    partOne.setIsCatchCertificateRequired(false);
    withAttachments(attachment(1, 0));

    assertThat(validator.isValid(partOne, null)).isTrue();
  }

  @Test
  void shouldReturnFalseIfCatchCertificateIsRequiredAndDetailsAreMissing() {
    partOne.setIsCatchCertificateRequired(true);
    withAttachments(attachment(1, 0));

    assertThat(validator.isValid(partOne, null)).isFalse();
  }

  @Test
  void shouldIgnoreNullAttachments() {
    List<CatchCertificateAttachment> attachments = new ArrayList<>();
    attachments.add(null);
    attachments.add(attachment(1, 1));
    partOne.setVeterinaryInformation(
        VeterinaryInformation.builder().catchCertificateAttachments(attachments).build());

    assertThat(validator.isValid(partOne, null)).isTrue();
  }

  @Test
  void shouldReturnTrueIfNoCommodityNeedsACatchCertificate() {
    withCommodities("020130");
    withAttachments(attachment(1, 0));

    assertThat(validator.isValid(partOne, null)).isTrue();
  }

  @Test
  void shouldReturnTrueIfThereAreNoCommodities() {
    partOne.setCommodities(null);
    withAttachments(attachment(1, 0));

    assertThat(validator.isValid(partOne, null)).isTrue();
  }

  @Test
  void shouldReturnFalseIfAnyCommodityNeedsACatchCertificateAndDetailsAreMissing() {
    withCommodities("020130", "16041100");
    withAttachments(attachment(1, 0));

    assertThat(validator.isValid(partOne, null)).isFalse();
  }

  private void withCommodities(String... commodityCodes) {
    partOne.setCommodities(Commodities.builder()
        .commodityComplement(List.of(commodityCodes).stream()
            .map(code -> CommodityComplement.builder().commodityID(code).build())
            .toList())
        .build());
  }

  private void withAttachments(CatchCertificateAttachment... attachments) {
    partOne.setVeterinaryInformation(
        VeterinaryInformation.builder().catchCertificateAttachments(List.of(attachments)).build());
  }

  private static CatchCertificateAttachment attachment(int numberOfCatchCertificates,
      int numberOfDetails) {
    return CatchCertificateAttachment.builder()
        .numberOfCatchCertificates(numberOfCatchCertificates)
        .catchCertificateDetails(Collections.nCopies(numberOfDetails,
            CatchCertificateDetails.builder().catchCertificateReference("REF").build()))
        .build();
  }
}
