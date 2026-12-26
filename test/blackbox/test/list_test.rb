# frozen_string_literal: true

require 'helper'

class ListTest < Minitest::Test
  include MasterHelpers

  def setup
    @game = FakeServer.new(2403)
    @game.heartbeat(MASTER, statechanged: 1)
    @game.next_query
  end

  def teardown
    @game.close
  end

  def test_the_master_sends_a_secure_challenge
    result = list_query(MASTER)
    assert_match(/\A\\basic\\\\secure\\[\x21-\x7e]{6}\z/, result[:challenge])
  end

  def test_enctype2_returns_the_encoded_list
    assert wait_until { listed_servers(MASTER).include?("#{SELF}:2403") }
  end

  def test_the_connection_is_closed_about_3_seconds_after_the_list
    result = list_query(MASTER)
    refute_empty result[:data]
    assert_in_delta 3.0, result[:closed_after], 1.0
  end

  def test_ofpmonitor_gets_its_own_list_format
    assert wait_until { listed_servers(MASTER).include?("#{SELF}:2403") }
    data = list_query(MASTER, ofpmonitor: true)[:data]
    assert_equal "\xff\xff\xff\xff".b, data[0, 4]
    ipv4, ipv6 = data[4, 8].unpack('NN')
    assert_equal 0, ipv6
    entries = data[12, ipv4].bytes.each_slice(6).map { |s| "#{s[0, 4].join('.')}:#{(s[4] << 8) | s[5]}" }
    assert_includes entries, "#{SELF}:2403"
    assert_equal 12 + ipv4, data.bytesize
  end

  def test_enctype0_gets_no_list_and_times_out
    result = list_query(MASTER, enctype: 0)
    assert_empty result[:data]
    assert_in_delta 10.0, result[:closed_after], 1.5
  end

  def test_a_wrong_validate_gets_no_list
    result = list_query(MASTER, validate: 'AAAAAAAA')
    assert_empty result[:data]
    assert_operator result[:closed_after], :<, 2
  end
end
